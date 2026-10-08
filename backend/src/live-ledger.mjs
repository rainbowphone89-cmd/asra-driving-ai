import { readFile, writeFile, rename } from 'node:fs/promises';
import { resolve } from 'node:path';

// Local DEV server only. One process per file; DynamoDB supplies cross-Lambda CAS.
export class FileLiveLedger {
  constructor(path = '.asra-c1-budget.json') { this.path = resolve(path); this.lock = Promise.resolve(); }
  async read() { try { return JSON.parse(await readFile(this.path, 'utf8')); } catch (e) { if (e.code === 'ENOENT') return null; throw e; } }
  async compareAndSet(version, value) {
    const previous = this.lock; let unlock;
    this.lock = new Promise(r => { unlock = r; });
    await previous;
    try {
      if (((await this.read())?.version || 0) !== version) return false;
      await writeFile(this.path + '.tmp', JSON.stringify(value), { mode: 0o600 });
      await rename(this.path + '.tmp', this.path); return true;
    } finally { unlock(); }
  }
}
export class DynamoLiveLedger {
  constructor(client, commands, table, key) { this.client = client; this.commands = commands; this.table = table; this.key = key; }
  async read() {
    const r = await this.client.send(new this.commands.GetItemCommand({ TableName: this.table, Key: { pk: { S: this.key } }, ConsistentRead: true }));
    return r.Item ? JSON.parse(r.Item.data.S) : null;
  }
  async compareAndSet(version, value) {
    try {
      await this.client.send(new this.commands.PutItemCommand({ TableName: this.table,
        Item: { pk: { S: this.key }, version: { N: String(value.version) }, data: { S: JSON.stringify(value) } },
        ConditionExpression: version === 0 ? 'attribute_not_exists(pk)' : '#v = :old',
        ...(version === 0 ? {} : { ExpressionAttributeNames: { '#v': 'version' }, ExpressionAttributeValues: { ':old': { N: String(version) } } }) }));
      return true;
    } catch (e) { if (e.name === 'ConditionalCheckFailedException') return false; throw e; }
  }
}
