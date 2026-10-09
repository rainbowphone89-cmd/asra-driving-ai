package com.rainbowphone89.asra.action

import android.Manifest
import android.app.Application
import android.os.Looper
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import com.kakaomobility.knsdk.KNLanguageType
import com.kakaomobility.knsdk.common.objects.KNError
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.rainbowphone89.asra.MainActivity
import com.rainbowphone89.asra.location.CanonicalLocation
import com.rainbowphone89.asra.location.DeviceLocationController
import com.rainbowphone89.asra.search.PlaceCandidate
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.lang.ref.WeakReference
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.atomic.AtomicInteger

/** Actual button, canonical evaluator/settlement, queued observer, D293/presenter/camera and D304.
 * Only native/vendor/provider configuration/effects are replaced. No physical claim. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[28],application=Application::class)
class CurrentLocationMapBootstrapIntegrationTest {
    private fun type(n:String)=Class.forName("com.rainbowphone89.asra.MainActivity$"+n)
    private fun get(x:Any,n:String)=x.javaClass.getDeclaredField(n).apply{isAccessible=true}.get(x)
    private fun set(x:Any,n:String,v:Any?)=x.javaClass.getDeclaredField(n).apply{isAccessible=true}.set(x,v)
    private fun call(x:Any,n:String,vararg args:Any?):Any?=try{x.javaClass.declaredMethods.first{it.name==n&&it.parameterCount==args.size}.apply{isAccessible=true}.invoke(x,*args)}catch(e:InvocationTargetException){throw e.targetException}
    private fun make(n:String,vararg args:Any?)=type(n).declaredConstructors.first{it.parameterCount==args.size}.apply{isAccessible=true}.newInstance(*args)
    private fun enum(n:String,v:String)=type(n).enumConstants.first{(it as Enum<*>).name==v}
    private fun proxy(n:String,body:(String,Array<out Any?>)->Any?)=Proxy.newProxyInstance(type(n).classLoader,arrayOf(type(n))){_,m,args->body(m.name,args?:emptyArray())}
    private fun fix(time:Long=System.currentTimeMillis())=CanonicalLocation(x=127.0,y=37.0,horizontalAccuracyMeters=2.0,source="fixture",resolvedAtEpochMillis=time)
    private fun idle()=shadowOf(Looper.getMainLooper()).idle()

    private inner class Fixture {
        // This fixture exercises the deterministic local interpreter path. Never inherit
        // a developer's live backend configuration or dispatch provider requests from units.
        val a = Mockito.mockConstruction(ModelInterpreterClient::class.java) { client, _ ->
            Mockito.`when`(client.isConfigured()).thenReturn(false)
        }.use { Robolectric.buildActivity(MainActivity::class.java).get() }
        val o=ActiveGuidanceObservationState("I1 integration")
        val x=LegacyGuidanceProcessContext.isolatedForTest()
        val owner=LegacySdkNoVendorEntryProvenance()
        val root:View
        val canvas:FrameLayout
        val bundle:Any
        val custody:LegacyActivityHostCustody
        val presentation:LegacySdkInitPresentationCustody
        val guard:LegacyViewMutationExclusion
        val join get()=get(a,"currentLocationBootstrap") as CurrentLocationMapBootstrap
        val action get()=get(a,"currentLocationActionSlot")!!
        val generation get()=get(action,"generation") as CurrentLocationMapBootstrap.Action
        val raw=Mockito.mock(KNNaviView::class.java)
        val children=mutableListOf<View>()
        val physical=mutableListOf<String>()
        val mapEffects=mutableListOf<String>()
        val camera=mutableListOf<String>()
        var rendererReady = true
        var cameraPostAccepted = true
        val cameraRetries = mutableListOf<Runnable>()
        val lifecycle=mutableListOf<String>()
        val hooks=mutableMapOf<String,()->Unit>()
        val failures=mutableSetOf<String>()
        val locations=mutableListOf<(CanonicalLocation)->Unit>()
        val errors=mutableListOf<(String)->Unit>()
        var completion:((KNError?)->Unit)?=null
        var vendorCalls=0
        var restKey="fixture-rest-key"
        val searchEntered=CountDownLatch(1)
        val searchRelease=CountDownLatch(1)
        val searchThread=AtomicReference<Thread>()
        val searchCalls=AtomicInteger()
        var holdSearch=false
        val candidate=PlaceCandidate("id","fixture place","address","road",127.0,37.0,20)
        var vendor:((KNError?)->Unit)->Unit={completion=it}
        val component=Any();val map=Any();val cameraTarget=Any()
        init {
            shadowOf(RuntimeEnvironment.getApplication() as Application).grantPermissions(
                Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.RECORD_AUDIO)
            set(a,"activeGuidanceObservation",o)
            set(a,"activeGuidanceCallbackBridge",ActiveGuidanceReadOnlyCallbackBridge(o))
            root=call(a,"createDrivingShell") as View
            canvas=Mockito.spy(get(a,"canvasHost") as FrameLayout);set(a,"canvasHost",canvas)
            Mockito.doAnswer{children.size}.`when`(canvas).childCount
            Mockito.doAnswer{children.firstOrNull()}.`when`(canvas).getChildAt(0)
            Mockito.`when`(raw.parent).thenAnswer{if(children.contains(raw))canvas else null}
            val controller=Mockito.mock(DeviceLocationController::class.java);set(a,"locationController",controller)
            Mockito.doAnswer{locations.add(it.getArgument(0));errors.add(it.getArgument(1));null}.`when`(controller)
                .requestCurrentLocation(Mockito.any<(CanonicalLocation)->Unit>() ?: {},Mockito.any<(String)->Unit>() ?: {})
            bundle=call(a,"publishDormantOriginalAViewOwner",x,a,o)!!
            custody=get(bundle,"custody") as LegacyActivityHostCustody
            presentation=get(bundle,"presentation") as LegacySdkInitPresentationCustody
            guard=get(bundle,"guard") as LegacyViewMutationExclusion
            call(a,"issueDormantOriginalANoVendorEntryBootstrap",x,owner,bundle)
            val bootstrap=get(get(a,"originalANoVendorEntryBootstrapLeaseSlot")!!,"scope")
            val r=lifecycle("RESUME",bootstrap)
            assertEquals("ACTIVATED",(get(r,"disposition") as Enum<*>).name)
            set(a,"currentLocationResumed",true)
        }
        fun button() {
            fun find(v:View):Button? {
                if(v is Button&&v.text.toString().contains("현재 위치 확인"))return v
                if(v is ViewGroup)for(i in 0 until v.childCount){val b=find(v.getChildAt(i));if(b!=null)return b}
                return null
            }
            requireNotNull(find(root)).performClick()
        }
        fun permissionButton():Any {
            shadowOf(RuntimeEnvironment.getApplication() as Application).denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
            button();return action
        }
        fun init():String {
            val args=make("DormantCanonicalSdkInitArguments","fixture-native-key","client",null,"user",KNLanguageType.KNLanguageType_KOREAN)
            val transport=proxy("DormantCanonicalSdkInitTransport"){n,v->check(n=="invoke");vendorCalls++;@Suppress("UNCHECKED_CAST") val cb=v[1] as (KNError?)->Unit;vendor(cb);null}
            return (call(a,"evaluateDormantOriginalACanonicalSdkInit",x,owner,bundle,args,LegacySdkInitMediationSupport(x.lineageHolder),transport) as Enum<*>).name
        }
        fun success(){requireNotNull(completion).invoke(null)}
        fun seam(n:String){hooks.remove(n)?.invoke();if(n in failures)throw IllegalStateException(n);assertFalse(Thread.holdsLock(o))}
        fun physical(n:String,v:Array<out Any?>):Any? {
            physical.add(n);seam(n)
            return when(n){"construct"->raw;"configure"->null;"remove"->{children.clear();null};"add"->{children.add(raw);null};else->error(n)}
        }
        fun maps(n:String,v:Array<out Any?>):Any? {
            mapEffects.add(n);seam(n)
            return when(n){"parent"->raw.parent;"childCount"->children.size;"childAt"->children.firstOrNull();"mapComponent"->component;"mapView"->map;"mapResume","mapPause"->null;else->error(n)}
        }
        fun cameras(n:String,v:Array<out Any?>):Any? {
            camera.add(n);seam(n)
            return when(n){"convert"->cameraTarget;"component"->component;"map"->map;"ready"->rendererReady
                "post"->{assertNull(get(presentation,"current"));cameraRetries.add(v[0] as Runnable);cameraPostAccepted}
                "animate"->null;else->error(n)}
        }
        fun lifecycle(kind:String,bootstrap:Any?=null):Any {
            val bridge=ActiveGuidanceReadOnlyCallbackBridge(o)
            val port=proxy("GenuineLifecycleEffectPort"){n,v->lifecycle.add(n)
                when(n){"begin"->{bridge.beginExternalEvent(v[0] as String);make("GenuineBridgeEntry",true,null)};"end"->{bridge.endExternalEvent();null};"framework","foreground","active","resign","background","locationStop","destroyCleanup"->null;else->maps(n,v)}
            }
            return call(a,"forwardDormantOriginalAGenuineLifecycle",bundle,enum("GenuineLifecycleEvent",kind),bootstrap,port)!!
        }
        fun lifecycleAttach():String {
            call(a,"loseDormantGroup3GenuineEntry",bundle)
            val selection=call(a,"selectDormantGroup3Resume",bundle)!!
            val result=lifecycle("RESUME")
            val factory:()->Any={proxy("DormantPhysicalViewTransport",::physical)}
            val r=call(a,"runDormantOriginalAGroup3PostResume",selection,result,proxy("Group3MapEffects",::maps),factory)!!
            return (get(r,"outcome") as Enum<*>).name
        }
        fun balanced(){assertNull(get(presentation,"current"));assertNull(get(guard,"current"));assertNull(get(a,"genuineLifecycleTurnSlot"));assertFalse(get(a,"sdkInitialized") as Boolean)}
        fun healthy(){assertEquals(listOf("construct","configure","remove","add"),physical);assertEquals(1,children.size);assertSame(raw,get(a,"naviView"));assertEquals("physical=$physical map=$mapEffects",1,mapEffects.count{it=="mapResume"});balanced()}
        fun native(body:()->Unit) {
            Mockito.mockConstruction(type("NativeDormantPhysicalViewTransport"),Mockito.withSettings().defaultAnswer{physical(it.method.name,it.arguments)}){_,_->seam("factory")}.use{
                Mockito.mockConstruction(type("NativeGroup3MapEffects"),Mockito.withSettings().defaultAnswer{maps(it.method.name,it.arguments)}).use{
                    Mockito.mockConstruction(type("NativeCurrentLocationCameraEffects"),Mockito.withSettings().defaultAnswer{cameras(it.method.name,it.arguments)}).use{
                        Mockito.mockConstruction(type("CurrentLocationProviderConfiguration"),Mockito.withSettings().defaultAnswer{restKey}).use{
                            Mockito.mockConstruction(type("NativeCurrentLocationSearchTransport"),Mockito.withSettings().defaultAnswer{
                                searchCalls.incrementAndGet()
                                searchThread.set(Thread.currentThread());searchEntered.countDown()
                                if(holdSearch)check(searchRelease.await(3,TimeUnit.SECONDS))
                                listOf(candidate)
                            }).use{body()}
                        }
                    }
                }
            }
        }
        fun policy()=call(a,"currentLocationControls") as CurrentLocationMapBootstrap.Controls
        fun readySearch() {
            button();init();success();idle();locations.single()(fix())
            assertTrue(policy().search)
            (get(a,"searchInput") as android.widget.EditText).setText("fixture query")
        }
        fun capturedSearch(body:(Runnable)->Unit) {
            val workers=mutableListOf<Runnable>()
            Mockito.mockConstruction(Thread::class.java) { _, context ->
                workers.add(context.arguments().single() as Runnable)
            }.use { threads ->
                call(a,"searchDestinationCandidates")
                assertEquals(1,workers.size)
                assertEquals(1,threads.constructed().size)
                Mockito.verify(threads.constructed().single(),Mockito.times(1)).start()
                body(workers.single())
            }
        }
        fun revoked(){call(a,"loseCurrentLocationAction",false)}
    }

    @Test fun R3T01ButtonCanonicalCommitQueueAttachesWithoutHome(){val f=Fixture();f.native{f.button();assertEquals("VENDOR_RETURNED",f.init());assertTrue(f.physical.isEmpty());f.success();assertTrue(f.physical.isEmpty());idle();f.healthy();assertEquals(1,f.vendorCalls)}}
    @Test fun R3T02ActionDoesNotCreateGenuineLifecycleTurnOrEvents(){val f=Fixture();f.native{val before=f.lifecycle.toList();f.button();f.init();f.success();idle();assertEquals(before,f.lifecycle);assertNull(get(f.a,"genuineLifecycleTurnSlot"));f.healthy()}}
    @Test fun R3T03InlineSuccessStagesUntilReturnAndInitAttemptRetirement(){val f=Fixture();f.native{f.button();f.vendor={it(null);assertNull(f.x.lineageHolder.currentLineage());assertTrue(f.physical.isEmpty());assertNotNull(get(f.presentation,"current"))};f.init();assertNull(get(f.presentation,"current"));assertTrue(f.physical.isEmpty());idle();f.healthy()}}
    @Test fun R3T04ThrowFailureConflictAndReturnedWaitingStayAttachZero(){for(case in 0..3){val f=Fixture();f.native{f.button();f.vendor={cb->when(case){0->{cb(null);throw IllegalStateException("vendor")};1->cb(Mockito.mock(KNError::class.java));2->{cb(null);cb(Mockito.mock(KNError::class.java))};3->f.completion=cb}};f.init();idle();assertTrue(f.physical.isEmpty());assertFalse(f.policy().options);f.balanced();assertEquals(1,f.vendorCalls)}}}
    @Test fun R3T05StaleActivityHostLineageCanvasObservationAndActionHaveNoEffects(){for(kind in listOf("action","canvas","observation","host","lineage","owner","context")){val f=Fixture();f.native{f.button();f.init();when(kind){"action"->call(f.a,"prepareCurrentLocationAction",true);"canvas"->set(f.a,"canvasHost",FrameLayout(RuntimeEnvironment.getApplication()));"observation"->set(f.a,"activeGuidanceObservation",ActiveGuidanceObservationState("successor"));"host"->f.custody.clearForPause {};"lineage"->f.x.lineageHolder.markUncertain((get(f.x.lineageHolder,"outstanding") as LegacySdkLineageHolder.InitRequest));"owner"->set(f.a,"originalAViewOwnerBundleSlot",null);"context"->set(f.bundle,"context",LegacyGuidanceProcessContext.isolatedForTest())};f.success();idle();assertTrue(f.physical.isEmpty());assertTrue(f.camera.isEmpty())}}}
    @Test fun R3T06ReentrantExternalSeamsDenyFollowingEffectsAndBalanceTerminals(){for(seam in listOf("factory","construct","configure","remove","add","mapComponent","mapView","mapResume","parent","childCount","childAt")){val f=Fixture();f.native{f.button();f.init();f.hooks[seam]={f.revoked()};f.success();idle();assertNull(get(f.presentation,"current"));assertNull(get(f.guard,"current"));assertTrue(f.camera.isEmpty());assertFalse(f.policy().options)}}}
    @Test fun R3T07DuplicateSuccessCannotConstructAddOrResumeAgain(){val f=Fixture();f.native{f.button();f.init();f.success();idle();f.success();idle();f.healthy();assertEquals(1,f.vendorCalls)}}
    @Test fun R3T08RepeatedButtonSharesPendingRequestAndOnlyLatestLocation(){val f=Fixture();f.native{f.button();val old=f.generation;f.init();f.button();assertEquals("BLOCKED",f.init());assertFalse(f.join.matches(old));f.locations[0](fix());assertNull(get(f.a,"lastLocation"));f.errors[0]("old error");val new=fix();f.locations[1](new);f.success();idle();assertSame(new,get(f.a,"lastLocation"));f.healthy();assertEquals(1,f.vendorCalls);assertEquals(1,f.camera.count{it=="animate"})}}
    @Test fun R3T09HealthyMapRefreshHasZeroInitConstructRemoveAddResume(){val f=Fixture();f.native{f.button();f.init();f.success();idle();val physical=f.physical.toList();val resumes=f.mapEffects.count{it=="mapResume"};f.button();assertEquals("CURRENT",f.init());idle();f.locations.last()(fix());assertEquals(physical,f.physical);assertEquals(resumes,f.mapEffects.count{it=="mapResume"});assertEquals(1,f.vendorCalls);assertEquals(1,f.camera.count{it=="animate"})}}
    @Test fun R3T10BothLocationMapOrdersRecenterExactlyOnce(){for(first in listOf(true,false)){val f=Fixture();f.native{f.button();f.init();val fix=fix();if(first)f.locations.single()(fix);f.success();idle();if(!first)f.locations.single()(fix);assertSame(fix,get(f.a,"lastLocation"));assertEquals(1,f.camera.count{it=="animate"});f.healthy()}}}
    @Test fun R3T11PermissionIntentSurvivesPauseButOldCodeCannotCompleteSuccessor(){val f=Fixture();f.native{val first=f.permissionButton();val code=get(first,"permissionCode") as Int;assertTrue(code > 20_000);assertNotEquals(1002,code);call(f.a,"loseCurrentLocationAction",true);f.lifecycle("PAUSE");assertSame(first,f.action);shadowOf(RuntimeEnvironment.getApplication() as Application).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION);f.a.onRequestPermissionsResult(code,arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),intArrayOf(0));assertTrue(f.locations.isEmpty());f.lifecycle("RESUME",get(get(f.a,"originalANoVendorEntryBootstrapLeaseSlot")!!,"scope"));set(f.a,"currentLocationResumed",true);call(f.a,"resumeCurrentLocationPermission");assertEquals(1,f.locations.size);f.init();f.success();idle();f.healthy();f.revoked();f.a.onRequestPermissionsResult(code,arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),intArrayOf(0));assertEquals(1,f.locations.size)}}
    @Test fun R3T11DeniedSupersededAndHostLostPermissionCannotStartWork() {
        for (case in listOf("denied", "superseded", "hostLost", "originalLost")) {
            val f=Fixture();f.native {
                val old=f.permissionButton();val code=get(old,"permissionCode") as Int
                when(case) {
                    "superseded" -> call(f.a,"prepareCurrentLocationAction",false)
                    "hostLost" -> f.custody.clearForPause {}
                    "originalLost" -> set(f.a,"originalAViewOwnerBundleSlot",null)
                }
                if(case!="denied") shadowOf(RuntimeEnvironment.getApplication() as Application)
                    .grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
                val successor=get(f.a,"currentLocationActionSlot")
                f.a.onRequestPermissionsResult(code,arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    intArrayOf(if(case=="denied") -1 else 0))
                idle();assertTrue(f.locations.isEmpty());assertEquals(0,f.vendorCalls)
                assertTrue(f.physical.isEmpty());assertFalse(f.policy().options)
                if(case=="denied") assertNull(get(f.a,"currentLocationActionSlot"))
                else assertSame(successor,get(f.a,"currentLocationActionSlot"))
            }
        }
    }
    @Test fun R3T06UiSetterReentryPreservesSuccessorAndSuppressesFollowingEffects() {
        val f=Fixture();f.native {
            f.button();val old=f.generation;f.init()
            val status=Mockito.spy(get(f.a,"statusView") as TextView);set(f.a,"statusView",status)
            Mockito.doAnswer {
                call(f.a,"prepareCurrentLocationAction",true)
                it.callRealMethod();null
            }.`when`(status).setText(Mockito.any(CharSequence::class.java))
            f.success();idle()
            assertFalse(f.join.matches(old));assertTrue(f.join.matches(f.generation))
            assertNotSame(old,f.generation);assertNull(get(f.action,"target"))
            assertTrue(f.camera.isEmpty());assertNull(get(f.a,"lastLocation"))
            assertFalse((get(f.a,"routeOptionButton") as Button).isEnabled)
            assertEquals(1,f.vendorCalls);assertEquals(1,f.locations.size);f.balanced()
        }
    }
    @Test fun R3T06ErrorFirstSetterReentryCannotWriteOldMessageIntoSuccessor() {
        val f=Fixture();f.native {
            f.button();val old=f.generation;val error=f.errors.single()
            val effects=mutableListOf<String>()
            val status=Mockito.spy(get(f.a,"statusView") as TextView);set(f.a,"statusView",status)
            val location=Mockito.spy(get(f.a,"locationView") as TextView);set(f.a,"locationView",location)
            Mockito.doAnswer {
                effects.add("location:"+it.getArgument<CharSequence>(0));it.callRealMethod();null
            }.`when`(location).setText(Mockito.any(CharSequence::class.java))
            Mockito.doAnswer {
                val text=it.getArgument<CharSequence>(0).toString()
                effects.add("status:$text");it.callRealMethod()
                if(text=="위치 확인 필요") {
                    call(f.a,"prepareCurrentLocationAction",true)
                    status.text="successor status";location.text="successor location"
                }
                null
            }.`when`(status).setText(Mockito.any(CharSequence::class.java))
            error("OLD REQUEST ERROR")
            assertEquals(listOf("status:위치 확인 필요","status:successor status","location:successor location"),effects)
            assertEquals("successor status",status.text.toString())
            assertEquals("successor location",location.text.toString())
            assertFalse(f.join.matches(old));assertTrue(f.join.matches(f.generation))
            assertNull(get(f.a,"lastLocation"));assertTrue(f.camera.isEmpty())
        }
    }
    @Test fun R3T06CurrentErrorWritesEachSetterExactlyOnceInOrder() {
        val f=Fixture();f.native {
            f.button();val effects=mutableListOf<String>()
            for(name in listOf("statusView","locationView")) {
                val view=Mockito.spy(get(f.a,name) as TextView);set(f.a,name,view)
                Mockito.doAnswer {
                    effects.add(name+":"+it.getArgument<CharSequence>(0));it.callRealMethod();null
                }.`when`(view).setText(Mockito.any(CharSequence::class.java))
            }
            f.errors.single()("current error")
            assertEquals(listOf("statusView:위치 확인 필요","locationView:current error"),effects)
        }
    }
    @Test fun R3T12BackgroundStopDestroyInvalidatePresentationAndReturnDoesNotRevive(){for(event in listOf("PAUSE","STOP","DESTROY")){val f=Fixture();f.native{f.button();f.init();f.revoked();f.lifecycle(event);f.success();idle();assertNotNull(f.x.lineageHolder.currentLineage());assertTrue(f.physical.isEmpty());set(f.a,"currentLocationResumed",true);idle();assertTrue(f.physical.isEmpty());assertFalse(f.policy().options)}}}
    @Test fun R3T13CurrentBeforeSubscribeAndPendingBeforeButtonBothWakeExactlyOnce(){for(alreadyCurrent in listOf(true,false)){val f=Fixture();f.native{if(alreadyCurrent){f.init();f.success()}else f.init();f.button();if(!alreadyCurrent)f.success();idle();f.healthy();assertEquals(1,f.vendorCalls)}}}
    @Test fun R3T14ActionLifecycleRaceBothOrdersProducesOneMapAndRetainedResumeOne(){for(lifecycleFirst in listOf(true,false)){val f=Fixture();f.native{f.button();f.init();f.success();if(lifecycleFirst)assertEquals("PRESENTED",f.lifecycleAttach());idle();val physical=f.physical.toList();val before=f.mapEffects.count{it=="mapResume"};assertEquals("VERIFIED",f.lifecycleAttach());assertEquals(before+1,f.mapEffects.count{it=="mapResume"});assertEquals(physical,f.physical);assertEquals(1,f.children.size);f.balanced()}}}
    @Test fun R3T15InitialNullLineageResumeCannotCatchUpButNewActionCan(){val f=Fixture();f.native{val selected=call(f.a,"selectDormantGroup3Resume",f.bundle)!!;val result=f.lifecycle("RESUME",get(get(f.a,"originalANoVendorEntryBootstrapLeaseSlot")!!,"scope"));f.init();f.success();val factory:()->Any={proxy("DormantPhysicalViewTransport",f::physical)};val denied=call(f.a,"runDormantOriginalAGroup3PostResume",selected,result,proxy("Group3MapEffects",f::maps),factory)!!;assertEquals("REFUSED",(get(denied,"outcome") as Enum<*>).name);assertTrue(f.physical.isEmpty());f.button();idle();f.healthy()}}
    @Test fun R3T16CameraRechecksEveryGetterConversionAndMembershipSeam(){for(seam in listOf("convert","component","map","ready","parent","childCount","childAt")){val f=Fixture();f.native{f.button();f.init();f.success();idle();f.hooks[seam]={f.revoked()};f.locations.single()(fix());assertEquals(0,f.camera.count{it=="animate"});assertNull(get(f.presentation,"current"));assertFalse(f.policy().options)}}}
    @Test fun R3T17ActualControlsDifferentiatePhysicalLocationProviderIdleAndGuideDenial(){val f=Fixture();f.native{f.button();f.init();f.success();idle();assertEquals(CurrentLocationMapBootstrap.Controls(false,false,false),f.policy());f.locations.single()(fix());assertEquals(CurrentLocationMapBootstrap.Controls(true,true,true),f.policy());f.restKey="";assertEquals(CurrentLocationMapBootstrap.Controls(false,true,true),f.policy());set(f.a,"guidanceActive",true);assertEquals(CurrentLocationMapBootstrap.Controls(false,false,false),f.policy());call(f.a,"toggleGuidance");assertEquals(1,f.vendorCalls)}}
    @Test fun R3T18SearchDraftAndCandidateRejectStaleGenerationAndCannotStartGuidance() {
        val f=Fixture();f.native {
            f.button();f.init();f.success();idle();val location=fix();f.locations.single()(location)
            fun search(waypoint:Boolean=false):Any {
                val revision=Any();set(f.a,"currentLocationSearchRevision",revision)
                return make("CurrentLocationSearch",f.generation,revision,get(f.a,"currentLocationDraftRevision"),location,"query",waypoint,f.x.lineageHolder,requireNotNull(f.generation.lineage))
            }
            val first=search()
            assertTrue(call(f.a,"currentLocationSearchFresh",first) as Boolean)
            call(f.a,"deliverCurrentLocationSearch",first,listOf(f.candidate))
            val results=get(f.a,"searchResults") as ViewGroup
            assertEquals(1,results.childCount)
            val candidate=results.getChildAt(0) as Button
            candidate.performClick()
            assertFalse(f.policy().guidance)
            assertEquals(1,f.vendorCalls)
            assertTrue((get(f.a,"statusView") as TextView).text.contains("길안내 준비 필요"))
            val old=search();call(f.a,"deliverCurrentLocationSearch",old,listOf(f.candidate))
            val staleButton=results.getChildAt(0) as Button
            call(f.a,"cycleRoutePriority")
            assertFalse(call(f.a,"currentLocationSearchFresh",old) as Boolean)
            val before=(get(f.a,"statusView") as TextView).text.toString()
            staleButton.performClick()
            call(f.a,"deliverCurrentLocationSearch",old,emptyList<PlaceCandidate>())
            assertEquals(before,(get(f.a,"statusView") as TextView).text.toString())
            call(f.a,"toggleWaypointSelection")
            val waypoint=search(true);call(f.a,"deliverCurrentLocationSearch",waypoint,listOf(f.candidate))
            (results.getChildAt(0) as Button).performClick()
            assertSame(f.candidate,get(f.a,"pendingWaypoint"))
            assertFalse(call(f.a,"currentLocationSearchFresh",waypoint) as Boolean)
            f.button();assertFalse(call(f.a,"currentLocationSearchFresh",old) as Boolean)
        }
    }
    @Test fun R3T18ActualWorkerAndQueuedResultRejectSupersededOriginal() {
        val f=Fixture();f.native {
            f.button();f.init();f.success();idle();f.locations.single()(fix())
            (get(f.a,"searchInput") as android.widget.EditText).setText("fixture query")
            f.holdSearch=true;call(f.a,"searchDestinationCandidates")
            assertTrue(f.searchEntered.await(2,TimeUnit.SECONDS))
            f.button();idle();val before=(get(f.a,"statusView") as TextView).text.toString()
            f.searchRelease.countDown();f.searchThread.get().join(2000)
            assertFalse(f.searchThread.get().isAlive);idle()
            assertEquals(before,(get(f.a,"statusView") as TextView).text.toString())
            assertEquals(0,(get(f.a,"searchResults") as ViewGroup).childCount)
        }
    }
    @Test fun R3T19RevokedLineageBlocksProviderBeforeQueuedActionCancellation() {
        val f=Fixture();f.native {
            f.readySearch();val generation=f.generation;val lineage=requireNotNull(generation.lineage)
            f.capturedSearch { worker ->
                val revision=get(f.a,"currentLocationSearchRevision");val draft=get(f.a,"currentLocationDraftRevision")
                requireNotNull(f.completion)(Mockito.mock(KNError::class.java))
                // Intentionally do not drain main: action/revision/draft still match.
                assertTrue(f.join.matches(generation));assertSame(generation,f.generation)
                assertSame(revision,get(f.a,"currentLocationSearchRevision"))
                assertSame(draft,get(f.a,"currentLocationDraftRevision"))
                assertFalse(f.x.lineageHolder.matchesCurrent(lineage))
                val before=(get(f.a,"statusView") as TextView).text.toString()
                worker.run()
                assertEquals(0,f.searchCalls.get())
                assertTrue(f.join.matches(generation))
                assertEquals(before,(get(f.a,"statusView") as TextView).text.toString())
                idle();assertFalse(f.join.matches(generation))
            }
        }
    }
    @Test fun R3T18CurrentLineageDispatchesExactlyOneProviderCallAndDelivers() {
        val f=Fixture();f.native {
            f.readySearch();f.capturedSearch { worker ->
                worker.run();assertEquals(1,f.searchCalls.get())
                assertEquals(0,(get(f.a,"searchResults") as ViewGroup).childCount)
                idle();assertEquals(1,(get(f.a,"searchResults") as ViewGroup).childCount)
                assertEquals("PHASE2 · 목적지 후보 1개",(get(f.a,"statusView") as TextView).text.toString())
            }
        }
    }

    /** Intercept only the actual captured obligation; its real canonical decision still runs. */
    private fun dispatchBoundary(worker: Runnable,
        body: (LegacySdkLineageHolder.Dispatch, () -> List<PlaceCandidate>) -> List<PlaceCandidate>?) {
        val search=worker.javaClass.declaredFields.single { it.type == type("CurrentLocationSearch") }
            .apply { isAccessible=true }.get(worker)
        val actual=get(search,"dispatch") as LegacySdkLineageHolder.Dispatch
        val intercepted=Mockito.spy(actual)
        Mockito.doAnswer { invocation ->
            @Suppress("UNCHECKED_CAST")
            body(actual, invocation.getArgument(0) as () -> List<PlaceCandidate>)
        }.`when`(intercepted).execute(Mockito.any<() -> List<PlaceCandidate>>() ?: { emptyList() })
        set(search,"dispatch",intercepted)
    }

    @Test fun R3T19RevocationWinsAtPostCheckPreAdmissionBoundaryProviderZero() {
        val f=Fixture();f.native {
            f.readySearch();val generation=f.generation;val lineage=requireNotNull(generation.lineage)
            f.capturedSearch { worker ->
                val revision=get(f.a,"currentLocationSearchRevision");val draft=get(f.a,"currentLocationDraftRevision")
                val before=(get(f.a,"statusView") as TextView).text.toString()
                var boundaries=0
                dispatchBoundary(worker) { actual, operation ->
                    // Worker has passed ALL old guards, including matchesCurrent, and is
                    // at the actual execute boundary. Revoke before its canonical decision.
                    boundaries++
                    assertTrue(f.x.lineageHolder.matchesCurrent(lineage))
                    requireNotNull(f.completion)(Mockito.mock(KNError::class.java))
                    assertFalse(f.x.lineageHolder.matchesCurrent(lineage))
                    // Intentionally do not process the queued action cancellation.
                    assertTrue(f.join.matches(generation));assertSame(generation,f.generation)
                    assertSame(revision,get(f.a,"currentLocationSearchRevision"))
                    assertSame(draft,get(f.a,"currentLocationDraftRevision"))
                    actual.execute(operation)
                }
                worker.run()
                assertEquals(1,boundaries);assertEquals(0,f.searchCalls.get())
                assertTrue(f.join.matches(generation))
                assertEquals(before,(get(f.a,"statusView") as TextView).text.toString())
                assertEquals(0,(get(f.a,"searchResults") as ViewGroup).childCount)
                idle();assertFalse(f.join.matches(generation))
            }
        }
    }

    @Test fun R3T19AdmissionWinsBeforeRevocationProviderOneResultAndUiZero() {
        val f=Fixture();f.native {
            f.readySearch();val generation=f.generation;val lineage=requireNotNull(generation.lineage)
            f.capturedSearch { worker ->
                val status=Mockito.spy(get(f.a,"statusView") as TextView);set(f.a,"statusView",status)
                val location=Mockito.spy(get(f.a,"locationView") as TextView);set(f.a,"locationView",location)
                val before=status.text.toString();val locationBefore=location.text.toString()
                var boundaries=0
                dispatchBoundary(worker) { actual, operation ->
                    actual.execute {
                        // This callback is entered ONLY AFTER the real READY->COMMITTED
                        // transition. Revoke before entering the transport: still legal once.
                        boundaries++
                        val lock=get(f.x.lineageHolder,"lock")!!
                        assertFalse(Thread.holdsLock(lock))
                        assertTrue(f.x.lineageHolder.matchesCurrent(lineage))
                        requireNotNull(f.completion)(Mockito.mock(KNError::class.java))
                        assertFalse(f.x.lineageHolder.matchesCurrent(lineage))
                        assertTrue(f.join.matches(generation)) // cancellation remains queued
                        assertNull(actual.execute { error("second committed operation") })
                        assertNull(f.x.lineageHolder.prepareDispatch(lineage).execute { error("future revoked operation") })
                        operation()
                    }
                }
                worker.run();assertEquals(1,boundaries);assertEquals(1,f.searchCalls.get())
                // Probe actual delivery BEFORE cancellation too: lineage alone must refuse.
                val search=worker.javaClass.declaredFields.single { it.type == type("CurrentLocationSearch") }
                    .apply { isAccessible=true }.get(worker)
                call(f.a,"deliverCurrentLocationSearch",search,listOf(f.candidate))
                assertTrue(f.join.matches(generation))
                assertEquals(0,(get(f.a,"searchResults") as ViewGroup).childCount)
                assertEquals(before,status.text.toString());assertEquals(locationBefore,location.text.toString())
                // Repeat the captured worker before queued cancellation: early lineage refusal.
                worker.run();assertEquals(1,f.searchCalls.get());assertEquals(1,boundaries)
                idle();assertFalse(f.join.matches(generation))
                assertEquals(0,(get(f.a,"searchResults") as ViewGroup).childCount)
                assertEquals(before,status.text.toString());assertEquals(locationBefore,location.text.toString())
                Mockito.verify(status,Mockito.never()).setText(Mockito.any<CharSequence>())
                Mockito.verify(location,Mockito.never()).setText(Mockito.any<CharSequence>())
            }
        }
    }
    private fun staleSearchDispatch(kind:String) {
        val f=Fixture();f.native {
            f.readySearch();f.capturedSearch { worker ->
                when(kind) {
                    "generation" -> f.join.deny(f.generation)
                    "revision" -> set(f.a,"currentLocationSearchRevision",Any())
                    "draft" -> set(f.a,"currentLocationDraftRevision",Any())
                }
                val before=(get(f.a,"statusView") as TextView).text.toString()
                worker.run();assertEquals(0,f.searchCalls.get());idle()
                assertEquals(before,(get(f.a,"statusView") as TextView).text.toString())
                assertEquals(0,(get(f.a,"searchResults") as ViewGroup).childCount)
            }
        }
    }
    @Test fun R3T18StaleGenerationBlocksProviderDispatch()=staleSearchDispatch("generation")
    @Test fun R3T18StaleSearchRevisionBlocksProviderDispatch()=staleSearchDispatch("revision")
    @Test fun R3T18StaleDraftBlocksProviderDispatch()=staleSearchDispatch("draft")
    @Test fun R3T19ResultDeliveryRechecksLineageAfterAuthorizedDispatch() {
        val f=Fixture();f.native {
            f.readySearch();f.capturedSearch { worker ->
                worker.run();assertEquals(1,f.searchCalls.get())
                val before=(get(f.a,"statusView") as TextView).text.toString()
                requireNotNull(f.completion)(Mockito.mock(KNError::class.java))
                assertTrue(f.join.matches(f.generation)) // Main cancellation is still queued.
                idle() // Result was queued first and must reject the revoked lineage itself.
                assertEquals(before,(get(f.a,"statusView") as TextView).text.toString())
                assertEquals(0,(get(f.a,"searchResults") as ViewGroup).childCount)
                assertFalse(f.join.matches(f.generation))
            }
        }
    }
    @Test fun R3T19PostSuccessContradictionRevokesFutureEffectsWithoutSecondVendor(){val f=Fixture();f.native{f.button();f.init();f.success();idle();f.locations.single()(fix());assertTrue(f.policy().options);requireNotNull(f.completion)(Mockito.mock(KNError::class.java));idle();assertFalse(f.policy().options);val camera=f.camera.toList();f.locations.single()(fix());assertEquals(camera,f.camera);f.button();assertEquals("BLOCKED",f.init());idle();assertEquals(1,f.vendorCalls);assertEquals(1,f.physical.count{it=="construct"})}}
    @Test fun R3T20ObserverHasOnlyWeakOriginalAndProcessFreeGenerationAndCancelSuppressesQueue(){val f=Fixture();f.native{f.button();val observer=get(f.action,"observer")!!;assertTrue(get(observer,"activity") is WeakReference<*>);val t=get(f.action,"ticket") as LegacySdkInitCompletionNotifications.Ticket;f.init();t.cancel();f.success();idle();assertTrue(f.physical.isEmpty());assertNotNull(f.x.lineageHolder.currentLineage())}}
    @Test fun R3T20QueuedUiSetterFailureDeniesActionWithoutBecomingVendorThrow() {
        val f=Fixture();f.native {
            f.button();val status=Mockito.spy(get(f.a,"statusView") as TextView);set(f.a,"statusView",status)
            Mockito.doThrow(IllegalStateException("UI delivery failure")).`when`(status).setText(Mockito.any(CharSequence::class.java))
            f.init();f.success();idle()
            assertNotNull(f.x.lineageHolder.currentLineage());assertFalse(f.policy().options)
            assertEquals(1,f.vendorCalls);f.balanced()
        }
    }
    @Test fun R3T21EveryAttachAndPresenterFailureRetiresFreshAttemptAndExclusion(){for(seam in listOf("construct","configure","remove","add","mapComponent","mapView","mapResume")){val f=Fixture();f.native{f.button();var initAttempt:Any?=null;f.vendor={initAttempt=get(f.presentation,"current");it(null)};f.hooks["construct"]={assertNotSame(initAttempt,get(f.presentation,"current"))};f.failures.add(seam);f.init();idle();assertNull(get(f.presentation,"current"));assertNull(get(f.guard,"current"));assertFalse(f.policy().options)}}}
    @Test fun R3T22ScopedLocationClosuresCannotWriteSuccessorOrCompleteFromOldError(){val f=Fixture();f.native{f.button();val oldFix=f.locations.single();val oldError=f.errors.single();f.button();val before=(get(f.a,"statusView") as TextView).text.toString();oldFix(fix());oldError("stale");assertEquals(before,(get(f.a,"statusView") as TextView).text.toString());assertNull(get(f.a,"lastLocation"));val current=fix();f.locations.last()(current);assertSame(current,get(f.a,"lastLocation"))}}
    private fun voiceAction() = VoiceAction(type = VoiceActionType.NAVIGATE_TO,
        destinationQuery = "영주역", rawTranscript = "영주역 가줘")
    private fun Fixture.voiceProposal(action: VoiceAction = voiceAction()): VoiceAction {
        call(a, "handlePhase4ActionPreview", action)
        assertTrue(searchEntered.await(3, TimeUnit.SECONDS))
        searchThread.get().join(3000)
        assertFalse(searchThread.get().isAlive)
        idle()
        return action
    }
    private fun mockMvpLaunch(body: (AtomicInteger) -> Unit) {
        val calls = AtomicInteger()
        Mockito.mockConstruction(type("NativeMvpVoiceGuidanceTransport"),
            Mockito.withSettings().defaultAnswer { calls.incrementAndGet(); null }).use { body(calls) }
    }

    @Test fun mvpT01CanonicalMapAndLocationPermitTheActualVoiceProviderPath() {
        val f = Fixture()
        f.native {
            f.readySearch(); f.voiceProposal()
            assertEquals(1, f.searchCalls.get())
            assertSame(f.candidate, (get(f.a, "pendingVoiceCandidates") as List<*>).single())
            assertNotNull(get(f.a, "mvpVoiceRequestSlot"))
        }
    }
    @Test fun mvpT02LegacyFalseDoesNotBlockCanonicalVoiceReadiness() {
        val f = Fixture()
        f.native {
            f.readySearch(); assertFalse(get(f.a, "sdkInitialized") as Boolean)
            f.voiceProposal(); assertEquals(1, f.searchCalls.get())
            assertFalse(get(f.a, "sdkInitialized") as Boolean)
        }
    }
    @Test fun mvpT03SupersededActionBlocksProviderDispatchAndLateResultDelivery() {
        val f = Fixture()
        f.native {
            f.readySearch()
            val stale = f.action
            f.button()
            assertNotSame(stale, f.action)
            call(f.a, "handlePhase4ActionPreview", voiceAction())
            assertEquals(0, f.searchCalls.get())
        }
        val late = Fixture()
        late.native {
            late.readySearch(); late.holdSearch = true
            call(late.a, "handlePhase4ActionPreview", voiceAction())
            assertTrue(late.searchEntered.await(3, TimeUnit.SECONDS))
            call(late.a, "loseCurrentLocationAction", false)
            late.searchRelease.countDown(); late.searchThread.get().join(3000); idle()
            assertTrue((get(late.a, "pendingVoiceCandidates") as List<*>).isEmpty())
        }
    }
    @Test fun mvpT04ExactConfirmationAllowsOneBoundVoiceLaunchAttempt() {
        val f = Fixture()
        f.native { mockMvpLaunch { launches ->
            f.readySearch(); f.voiceProposal()
            call(f.a, "handlePhase4Confirmation", VoiceConfirmationDecision.CONFIRM, "네")
            assertEquals(1, launches.get())
            val launch = get(f.a, "mvpVoiceLaunchSlot")!!
            assertSame(f.candidate, get(launch, "candidate"))
            val context = get(get(launch, "request")!!, "context")!!
            assertSame(f.raw, get(get(context, "target")!!, "raw"))
            assertSame(f.generation, get(context, "generation"))
            call(f.a, "handlePhase4Confirmation", VoiceConfirmationDecision.CONFIRM, "네")
            assertEquals(1, launches.get())
        } }
    }
    @Test fun mvpT05PauseBetweenProposalAndConfirmationBlocksGuidance() {
        val f = Fixture()
        f.native { mockMvpLaunch { launches ->
            f.readySearch(); f.voiceProposal()
            call(f.a, "loseCurrentLocationAction", false)
            call(f.a, "handlePhase4Confirmation", VoiceConfirmationDecision.CONFIRM, "네")
            assertEquals(0, launches.get())
            assertNull(get(f.a, "mvpVoiceLaunchSlot"))
        } }
    }
    @Test fun mvpT06CandidateReplacementCannotReuseAnOldConfirmation() {
        val f = Fixture()
        f.native { mockMvpLaunch { launches ->
            f.readySearch(); f.voiceProposal()
            set(f.a, "pendingVoiceCandidates", listOf(f.candidate.copy()))
            call(f.a, "handlePhase4Confirmation", VoiceConfirmationDecision.CONFIRM, "네")
            assertEquals(0, launches.get())
        } }
    }
    @Test fun mvpT07NoConfirmationHasZeroGuidanceEffects() {
        val f = Fixture()
        f.native { mockMvpLaunch { launches ->
            f.readySearch(); f.voiceProposal(); idle()
            assertEquals(0, launches.get()); assertFalse(get(f.a, "guidanceActive") as Boolean)
        } }
    }
    @Test fun mvpT08ManualLegacyEntryDoesNotGainCanonicalAuthority() {
        val f = Fixture()
        f.native { mockMvpLaunch { launches ->
            f.readySearch()
            call(f.a, "startGuidanceWithGoalPoi", "fixture", Mockito.mock(com.kakaomobility.knsdk.common.objects.KNPOI::class.java), null, null, null)
            assertEquals(0, launches.get()); assertFalse(get(f.a, "guidanceActive") as Boolean)
            assertNull(get(f.a, "mvpVoiceLaunchSlot"))
        } }
    }
    @Test fun mvpT09ActiveOrPendingGuidancePreventsAnotherLaunch() {
        val f = Fixture()
        f.native { mockMvpLaunch { launches ->
            f.readySearch(); f.voiceProposal()
            call(f.a, "handlePhase4Confirmation", VoiceConfirmationDecision.CONFIRM, "네")
            assertEquals(1, launches.get())
            call(f.a, "handlePhase4ActionPreview", voiceAction())
            assertEquals(1, f.searchCalls.get())
            assertEquals(1, launches.get())
        } }
        val active = Fixture()
        active.native {
            active.readySearch(); set(active.a, "guidanceActive", true)
            call(active.a, "handlePhase4ActionPreview", voiceAction())
            assertEquals(0, active.searchCalls.get())
        }
    }
    @Test fun mvpT10CanonicalVoiceFlowNeverRestoresLegacySdkInitialized() {
        val f = Fixture()
        f.native { mockMvpLaunch {
            f.readySearch(); f.voiceProposal()
            call(f.a, "handlePhase4Confirmation", VoiceConfirmationDecision.CONFIRM, "네")
            assertFalse(get(f.a, "sdkInitialized") as Boolean)
        } }
    }

    @Test fun mvpT11NavigationVoiceRefusesAsraTtsFocus() {
        val f = Fixture()
        set(f.a, "navigationVoiceActive", true)
        assertEquals(false, call(f.a, "requestAsraTtsAudioFocus"))
    }

    @Test fun mvpT12FirstMicrophoneGrantPrecedesCanonicalMapAndConfirmedVoiceLaunch() {
        for (grantBeforeResume in listOf(true, false)) {
            val f = Fixture()
            shadowOf(RuntimeEnvironment.getApplication() as Application).denyPermissions(Manifest.permission.RECORD_AUDIO)
            f.native { mockMvpLaunch { launches ->
                f.button() // The only Current Location press.
                val pending = f.action
                val code = get(pending, "permissionCode") as Int
                val permission = requireNotNull(shadowOf(f.a).lastRequestedPermission)
                assertArrayEquals(arrayOf(Manifest.permission.RECORD_AUDIO), permission.requestedPermissions)
                assertEquals(code, permission.requestCode)
                assertNotEquals(1002, code)
                assertTrue(f.generation.permissionPending)
                assertTrue(f.locations.isEmpty()); assertTrue(f.physical.isEmpty())
                call(f.a, "loseCurrentLocationAction", true); f.lifecycle("PAUSE")
                assertSame(pending, f.action)
                fun grant() {
                    shadowOf(RuntimeEnvironment.getApplication() as Application).grantPermissions(Manifest.permission.RECORD_AUDIO)
                    f.a.onRequestPermissionsResult(code, arrayOf(Manifest.permission.RECORD_AUDIO), intArrayOf(0))
                }
                if (grantBeforeResume) { grant(); assertTrue(f.locations.isEmpty()) }
                f.lifecycle("RESUME", get(get(f.a, "originalANoVendorEntryBootstrapLeaseSlot")!!, "scope"))
                set(f.a, "currentLocationResumed", true)
                if (!grantBeforeResume) grant()
                call(f.a, "resumeCurrentLocationPermission")
                assertEquals(1, f.locations.size)
                f.init(); f.success(); idle(); f.locations.single()(fix())
                assertTrue(f.policy().search); assertNotNull(get(f.action, "target"))
                val recognizer = Mockito.mock(android.speech.SpeechRecognizer::class.java)
                set(f.a, "speechRecognizer", recognizer)
                Mockito.mockStatic(android.speech.SpeechRecognizer::class.java).use { speech ->
                    speech.`when`<Boolean> { android.speech.SpeechRecognizer.isRecognitionAvailable(f.a) }.thenReturn(true)
                    call(f.a, "ensureMicrophoneAndStartVoiceTest")
                    Mockito.verify(recognizer).startListening(Mockito.any(android.content.Intent::class.java))
                    assertSame(permission, shadowOf(f.a).lastRequestedPermission)
                }
                assertSame(pending, f.action)
                f.voiceProposal(); assertSame(f.candidate, (get(f.a, "pendingVoiceCandidates") as List<*>).single())
                assertEquals(0, launches.get())
                call(f.a, "handlePhase4Confirmation", VoiceConfirmationDecision.CONFIRM, "네")
                assertEquals(1, launches.get()); assertFalse(get(f.a, "sdkInitialized") as Boolean)
            } }
        }
    }

    @Test fun mvpT13MicrophonePermissionCallbackCannotReviveACompletedActionAfterPause() {
        val f = Fixture()
        shadowOf(RuntimeEnvironment.getApplication() as Application).denyPermissions(Manifest.permission.RECORD_AUDIO)
        f.native {
            f.button(); val pending = f.action; val code = get(pending, "permissionCode") as Int
            shadowOf(RuntimeEnvironment.getApplication() as Application).grantPermissions(Manifest.permission.RECORD_AUDIO)
            f.a.onRequestPermissionsResult(code, arrayOf(Manifest.permission.RECORD_AUDIO), intArrayOf(0))
            f.init(); f.success(); idle(); f.locations.single()(fix())
            assertTrue(f.policy().search)
            f.voiceProposal()
            val request = get(f.a, "mvpVoiceRequestSlot")!!
            call(f.a, "loseCurrentLocationAction", true); f.lifecycle("PAUSE")
            assertNull(get(f.a, "currentLocationActionSlot")); assertNull(get(f.a, "mvpVoiceRequestSlot"))
            assertEquals(false, call(get(request, "session")!!, "current"))
            // Canonical initialization consumed the one-use bootstrap before this pause.
            assertNull(get(f.a, "originalANoVendorEntryBootstrapLeaseSlot"))
            val resumed = f.lifecycle("RESUME")
            assertEquals("ACTIVATED", (get(resumed, "disposition") as Enum<*>).name)
            set(f.a, "currentLocationResumed", true)
            f.a.onRequestPermissionsResult(code, arrayOf(Manifest.permission.RECORD_AUDIO), intArrayOf(0))
            call(f.a, "resumeCurrentLocationPermission")
            assertNull(get(f.a, "currentLocationActionSlot")); assertFalse(f.policy().search)
            assertNull(call(f.a, "captureMvpReadyContext")); assertEquals(1, f.locations.size)
            assertEquals(1, f.searchCalls.get()); assertFalse(get(f.a, "sdkInitialized") as Boolean)
        }
    }

    @Test fun mvpT14FirstLocationAndMicrophoneRequestStillRequiresFineLocationGrant() {
        val f = Fixture()
        shadowOf(RuntimeEnvironment.getApplication() as Application).denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.RECORD_AUDIO)
        f.native {
            f.button(); val pending = f.action; val code = get(pending, "permissionCode") as Int
            val permission = requireNotNull(shadowOf(f.a).lastRequestedPermission)
            assertArrayEquals(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.RECORD_AUDIO), permission.requestedPermissions)
            call(f.a, "loseCurrentLocationAction", true); f.lifecycle("PAUSE")
            shadowOf(RuntimeEnvironment.getApplication() as Application).grantPermissions(Manifest.permission.RECORD_AUDIO)
            f.a.onRequestPermissionsResult(code, permission.requestedPermissions, intArrayOf(-1, -1, 0))
            assertNull(get(f.a, "currentLocationActionSlot"))
            assertTrue(f.locations.isEmpty()); assertTrue(f.physical.isEmpty())
            assertEquals(0, f.searchCalls.get()); assertNull(get(f.a, "mvpVoiceLaunchSlot"))
        }
    }

    private fun productFlow(f: Fixture) = get(f.a, "foregroundVoice") as ForegroundVoiceController
    private fun productSpeech(body: (SpeechRecognizer) -> Unit) {
        val recognizer = Mockito.mock(SpeechRecognizer::class.java)
        Mockito.mockConstruction(type("HandsFreeSpeechService"),
            Mockito.withSettings().defaultAnswer {
                when (it.method.name) { "available" -> true; "create" -> recognizer; else -> null }
            }).use { body(recognizer) }
    }
    private fun listener(recognizer: SpeechRecognizer) = Mockito.mockingDetails(recognizer).invocations
        .last { it.method.name == "setRecognitionListener" }.arguments[0] as RecognitionListener
    private fun recognized(vararg text: String) = Bundle().apply {
        putStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION, arrayListOf(*text))
    }
    private fun awaitProductCandidate(f: Fixture) {
        assertTrue(f.searchEntered.await(3, TimeUnit.SECONDS))
        f.searchThread.get().join(3000)
        assertFalse(f.searchThread.get().isAlive)
        idle()
        assertSame(f.candidate, (get(f.a, "pendingVoiceCandidates") as List<*>).single())
        assertNotNull(get(f.a, "handsFreeCandidate"))
    }

    @Test fun uxT01AcceptedForegroundAutomaticallyBootstrapsAndRecentersWithoutTap() {
        val f = Fixture()
        f.native {
            call(f.a, "resumeHandsFreeProduct") // Tail of the fixture's accepted genuine RESUME.
            assertEquals(1, f.locations.size)
            repeat(4) { call(f.a, "continueHandsFreeSetup") }
            assertEquals(1, f.locations.size)
            f.init(); f.success(); idle(); f.locations.single()(fix())
            f.healthy(); assertTrue(f.policy().search)
            assertEquals(1, f.camera.count { it == "animate" })
            assertEquals(ForegroundVoiceController.State.WAKE_LISTENING, productFlow(f).state)
        }
    }

    @Test fun uxT02PermissionSettlementAndGenuineResumeBothPrecedeAutomaticBootstrap() {
        for (grantBeforeResume in listOf(true, false)) {
            val f = Fixture()
            val permissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.RECORD_AUDIO)
            shadowOf(RuntimeEnvironment.getApplication() as Application).denyPermissions(*permissions)
            f.native {
                call(f.a, "resumeHandsFreeProduct")
                val request = requireNotNull(shadowOf(f.a).lastRequestedPermission)
                assertArrayEquals(permissions, request.requestedPermissions)
                assertNull(get(f.a, "currentLocationActionSlot"))
                assertTrue(f.locations.isEmpty()); assertEquals(0, f.vendorCalls)
                call(f.a, "suspendHandsFreeProduct")
                call(f.a, "loseCurrentLocationAction", true); f.lifecycle("PAUSE")
                fun grant() {
                    shadowOf(RuntimeEnvironment.getApplication() as Application).grantPermissions(*permissions)
                    f.a.onRequestPermissionsResult(request.requestCode, permissions, intArrayOf(0, 0, 0))
                }
                if (grantBeforeResume) { grant(); assertTrue(f.locations.isEmpty()) }
                val resumed = f.lifecycle("RESUME", get(get(f.a, "originalANoVendorEntryBootstrapLeaseSlot")!!, "scope"))
                assertEquals("ACTIVATED", (get(resumed, "disposition") as Enum<*>).name)
                set(f.a, "currentLocationResumed", true); call(f.a, "resumeHandsFreeProduct")
                if (!grantBeforeResume) { assertTrue(f.locations.isEmpty()); grant() }
                repeat(3) { call(f.a, "continueHandsFreeSetup") }
                assertEquals(1, f.locations.size)
                f.init(); f.success(); idle(); f.locations.single()(fix())
                f.healthy(); assertTrue(f.policy().search)
            }
        }
    }

    @Test fun uxT03NoSameGenerationLoopButLaterGenuineResumeCanStartFreshAction() {
        val f = Fixture()
        f.native {
            call(f.a, "resumeHandsFreeProduct"); val first = f.action
            f.errors.single()("location unavailable")
            repeat(5) { call(f.a, "continueHandsFreeSetup"); call(f.a, "refreshHandsFreeProduct") }
            assertEquals(1, f.locations.size); assertSame(first, f.action)
            call(f.a, "suspendHandsFreeProduct"); call(f.a, "loseCurrentLocationAction", true)
            f.lifecycle("PAUSE")
            f.lifecycle("RESUME", get(get(f.a, "originalANoVendorEntryBootstrapLeaseSlot")!!, "scope"))
            set(f.a, "currentLocationResumed", true); call(f.a, "resumeHandsFreeProduct")
            assertEquals(2, f.locations.size); assertNotSame(first, f.action)
            f.locations.first()(fix()); assertNull(get(f.a, "lastLocation"))
        }
    }

    @Test fun uxT04SmallManualRecenterFallbackCannotGraftOldLocation() {
        val f = Fixture()
        f.native {
            call(f.a, "resumeHandsFreeProduct"); val first = f.action
            call(f.a, "retryHandsFreeLocation")
            assertNotSame(first, f.action); assertEquals(2, f.locations.size)
            f.locations.first()(fix()); assertNull(get(f.a, "lastLocation"))
            f.init(); f.success(); idle(); val current = fix(); f.locations.last()(current)
            assertSame(current, get(f.a, "lastLocation")); f.healthy()
            assertEquals(1, f.camera.count { it == "animate" })
        }
    }

    @Test fun uxT05DefaultMapShellHidesAllEngineeringControlsAndDeliberateDebugGestureTogglesPanel() {
        val f = Fixture()
        val panel = get(f.a, "developerPanel") as View
        assertEquals(View.GONE, panel.visibility)
        val canvas = get(f.a, "canvasHost") as View
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, canvas.layoutParams.width)
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, canvas.layoutParams.height)
        val visible = mutableListOf<View>()
        fun visit(view: View) {
            if (view.visibility != View.VISIBLE) return
            visible += view
            if (view is ViewGroup) for (i in 0 until view.childCount) visit(view.getChildAt(i))
        }
        visit(f.root)
        assertFalse(visible.any { it is android.widget.EditText })
        val text = visible.filterIsInstance<TextView>().joinToString("\n") { it.text.toString() }
        for (hidden in listOf("목적지 검색", "경유지 설정 테스트", "경로옵션", "G6", "PHASE", "BLOCKED_M2", "MODEL_PENDING"))
            assertFalse(hidden, text.contains(hidden))
        val chip = get(f.a, "productStatus") as View
        assertTrue(chip.performLongClick()); assertEquals(View.VISIBLE, panel.visibility)
        assertTrue(chip.performLongClick()); assertEquals(View.GONE, panel.visibility)
        assertFalse(get(f.a, "sdkInitialized") as Boolean)
    }

    @Test fun uxT06WakeOnlyAcknowledgesThenCapturesDestinationWithoutAnotherButton() {
        val f = Fixture()
        f.native { productSpeech { speech ->
            f.readySearch(); call(f.a, "resumeHandsFreeProduct")
            call(f.a, "startHandsFreeListening")
            listener(speech).onResults(recognized("아스라야"))
            assertEquals(0, f.searchCalls.get())
            call(f.a, "startHandsFreeListening")
            assertEquals(ForegroundVoiceController.Mode.COMMAND, productFlow(f).session!!.mode)
            listener(speech).onResults(recognized("영주역 가줘"))
            awaitProductCandidate(f)
            assertEquals("영주역 가줘", (get(f.a, "pendingVoiceAction") as VoiceAction).rawTranscript)
        } }
    }

    @Test fun uxT07WakeCommandUsesExistingInterpreterAndAutomaticNeLaunchesExactCandidateOnce() {
        val f = Fixture()
        f.native { productSpeech { speech -> mockMvpLaunch { launches ->
            f.readySearch(); call(f.a, "resumeHandsFreeProduct")
            call(f.a, "startHandsFreeListening")
            listener(speech).onResults(recognized("아스라 야 영주역 가줘"))
            awaitProductCandidate(f)
            assertEquals("영주역 가줘", (get(f.a, "pendingVoiceAction") as VoiceAction).rawTranscript)
            assertEquals(0, launches.get())
            call(f.a, "startHandsFreeListening")
            assertEquals(ForegroundVoiceController.Mode.CONFIRMATION, productFlow(f).session!!.mode)
            val confirm = listener(speech)
            confirm.onResults(recognized("네"))
            assertEquals(1, launches.get())
            val launch = get(f.a, "mvpVoiceLaunchSlot")!!
            assertSame(f.candidate, get(launch, "candidate"))
            val context = get(get(launch, "request")!!, "context")!!
            assertSame(f.generation, get(context, "generation"))
            assertSame(f.raw, get(get(context, "target")!!, "raw"))
            confirm.onResults(recognized("네")); assertEquals(1, launches.get())
            assertFalse(get(f.a, "sdkInitialized") as Boolean)
        } } }
    }

    @Test fun uxT08UnrelatedSpeechCannotSearchAndOneRecognizerIsArmedAtATime() {
        val f = Fixture()
        f.native { productSpeech { speech ->
            f.readySearch(); call(f.a, "resumeHandsFreeProduct")
            call(f.a, "startHandsFreeListening"); call(f.a, "startHandsFreeListening")
            Mockito.verify(speech, Mockito.times(1)).startListening(Mockito.any(android.content.Intent::class.java))
            val old = listener(speech); old.onResults(recognized("영주역 가줘"))
            assertEquals(0, f.searchCalls.get()); assertNull(productFlow(f).turn)
            call(f.a, "startHandsFreeListening")
            Mockito.verify(speech, Mockito.times(2)).startListening(Mockito.any(android.content.Intent::class.java))
            old.onResults(recognized("아스라야 영주역 가줘"))
            assertEquals(0, f.searchCalls.get()); assertNotNull(productFlow(f).session)
        } }
    }

    @Test fun uxT09RealCandidateConfirmationWaitsForMatchingTtsCompletionAndPauseRejectsOldResult() {
        val f = Fixture()
        f.native { productSpeech { speech ->
            f.readySearch(); call(f.a, "resumeHandsFreeProduct")
            val tts = Mockito.mock(TextToSpeech::class.java)
            val manager = Mockito.mock(AudioManager::class.java)
            Mockito.`when`(manager.requestAudioFocus(Mockito.any(AudioFocusRequest::class.java)))
                .thenReturn(AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
            set(f.a, "textToSpeech", tts); set(f.a, "ttsReady", true); set(f.a, "audioManager", manager)
            call(f.a, "startHandsFreeListening")
            listener(speech).onResults(recognized("아스라야 영주역 가줘")); awaitProductCandidate(f)
            assertNotNull(productFlow(f).audio); assertNull(productFlow(f).session)
            call(f.a, "startHandsFreeListening")
            Mockito.verify(speech, Mockito.times(1)).startListening(Mockito.any(android.content.Intent::class.java))
            val spoken = Mockito.mockingDetails(tts).invocations.single { it.method.name == "speak" }
            assertEquals(f.candidate.name + "으로 안내할까요?", spoken.arguments[0])
            val id = spoken.arguments[3] as String
            call(f.a, "finishHandsFreePrompt", "old-id"); assertNotNull(productFlow(f).audio)
            call(f.a, "finishHandsFreePrompt", id)
            call(f.a, "startHandsFreeListening"); val old = listener(speech)
            assertEquals(ForegroundVoiceController.Mode.CONFIRMATION, productFlow(f).session!!.mode)
            call(f.a, "suspendHandsFreeProduct"); call(f.a, "loseCurrentLocationAction", true)
            f.lifecycle("PAUSE")
            old.onResults(recognized("네"))
            assertNull(productFlow(f).generation); assertNull(get(f.a, "currentLocationActionSlot"))
            assertNull(get(f.a, "mvpVoiceLaunchSlot")); assertNull(get(f.a, "handsFreeCandidate"))
            assertFalse(get(f.a, "sdkInitialized") as Boolean)
        } }
    }

    @Test fun uxT10ActualNavigationAudioCallbacksCancelRecognizerAndAsraTtsThenRearmWake() {
        val f = Fixture()
        f.native { productSpeech { speech ->
            f.readySearch(); call(f.a, "resumeHandsFreeProduct"); call(f.a, "startHandsFreeListening")
            val old = listener(speech)
            val tts = Mockito.mock(TextToSpeech::class.java)
            Mockito.`when`(tts.isSpeaking).thenReturn(true); set(f.a, "textToSpeech", tts)
            val guidance = Mockito.mock(com.kakaomobility.knsdk.guidance.knguidance.KNGuidance::class.java)
            val voice = Mockito.mock(com.kakaomobility.knsdk.guidance.knguidance.voiceguide.KNGuide_Voice::class.java)
            f.a.willPlayVoiceGuide(guidance, voice)
            assertEquals(ForegroundVoiceController.State.SUSPENDED_FOR_NAV_VOICE, productFlow(f).state)
            Mockito.verify(speech).cancel(); Mockito.verify(speech).destroy(); Mockito.verify(tts).stop()
            old.onResults(recognized("아스라야 영주역 가줘")); assertEquals(0, f.searchCalls.get())
            call(f.a, "startHandsFreeListening")
            Mockito.verify(speech, Mockito.times(1)).startListening(Mockito.any(android.content.Intent::class.java))
            f.a.didFinishPlayVoiceGuide(guidance, voice); call(f.a, "startHandsFreeListening")
            assertEquals(ForegroundVoiceController.Mode.WAKE, productFlow(f).session!!.mode)
            Mockito.verify(speech, Mockito.times(2)).startListening(Mockito.any(android.content.Intent::class.java))
            assertFalse(get(f.a, "sdkInitialized") as Boolean)
        } }
    }

    @Test fun uxT11RendererBindingMustFinishBeforeTheAutomaticLocationMovementIsConsumed() {
        for (locationFirst in listOf(true, false)) {
            val f = Fixture(); f.rendererReady = false
            f.native {
                call(f.a, "resumeHandsFreeProduct")
                f.init()
                val current = fix()
                if (locationFirst) f.locations.single()(current)
                f.success(); idle()
                if (!locationFirst) f.locations.single()(current)
                assertEquals(0, f.camera.count { it == "animate" })
                assertFalse(f.generation.cameraConsumed)
                assertEquals(1, f.cameraRetries.size)
                val first = f.cameraRetries.single()
                assertTrue(get(first, "host") is WeakReference<*>)
                assertTrue(get(first, "action") is WeakReference<*>)
                first.run() // Still binding: no move and exactly one replacement task.
                assertEquals(2, f.cameraRetries.size)
                first.run() // Duplicate old task cannot clear or run its replacement.
                assertEquals(2, f.cameraRetries.size)
                f.rendererReady = true
                f.cameraRetries.last().run()
                f.cameraRetries.last().run()
                assertEquals(1, f.camera.count { it == "animate" })
                assertTrue(f.generation.cameraConsumed)
                assertSame(current, get(f.a, "lastLocation"))
                assertEquals(1, f.vendorCalls)
                f.healthy()
            }
        }
    }

    @Test fun uxT12QueuedCameraCannotCrossPauseSuccessorPermissionLineageMembershipOrGuidance() {
        for (case in listOf("pause", "successor", "permission", "lineage", "membership", "guidance")) {
            val f = Fixture(); f.rendererReady = false
            f.native {
                f.button(); f.init(); f.success(); idle(); f.locations.single()(fix())
                val generation = f.generation
                val queued = f.cameraRetries.single()
                when (case) {
                    "pause" -> { f.revoked(); f.lifecycle("PAUSE") }
                    "successor" -> f.button()
                    "permission" -> shadowOf(RuntimeEnvironment.getApplication() as Application)
                        .denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
                    "lineage" -> { requireNotNull(f.completion)(Mockito.mock(KNError::class.java)); idle() }
                    "membership" -> f.children.clear()
                    "guidance" -> set(f.a, "guidanceActive", true)
                }
                f.rendererReady = true
                queued.run()
                assertEquals(case, 0, f.camera.count { it == "animate" })
                assertFalse(case, generation.cameraConsumed)
                assertEquals(case, 1, f.cameraRetries.size)
                f.balanced()
            }
        }
    }

    @Test fun uxT13UnreadyRendererHasABoundedWaitAndCannotStartASecondBootstrap() {
        val f = Fixture(); f.rendererReady = false
        f.native {
            call(f.a, "resumeHandsFreeProduct")
            f.init(); f.success(); idle(); f.locations.single()(fix())
            val queued = f.cameraRetries.single()
            shadowOf(Looper.getMainLooper()).idleFor(10, TimeUnit.SECONDS)
            f.rendererReady = true
            queued.run()
            repeat(3) { call(f.a, "continueHandsFreeSetup"); queued.run() }
            assertEquals(0, f.camera.count { it == "animate" })
            assertFalse(f.generation.cameraConsumed)
            assertTrue(get(f.action, "cameraExpired") as Boolean)
            assertEquals(1, f.cameraRetries.size)
            assertEquals(1, f.locations.size)
            assertEquals(1, f.vendorCalls)
            f.balanced()
        }
    }

    @Test fun uxT14CameraQueueFailureAndReentrantReadinessLossHaveNoMovement() {
        for (case in listOf("queue", "ready", "membership")) {
            val f = Fixture(); f.rendererReady = false
            f.native {
                f.button(); f.init(); f.success(); idle()
                if (case == "queue") f.cameraPostAccepted = false
                else if (case == "ready") f.hooks["ready"] = { f.revoked() }
                else f.hooks["ready"] = { f.children.clear() }
                val action = f.action
                f.locations.single()(fix())
                assertEquals(0, f.camera.count { it == "animate" })
                assertNull(get(action, "cameraRetry"))
                if (case == "queue") {
                    assertTrue(get(action, "cameraExpired") as Boolean)
                    f.rendererReady = true
                    f.cameraRetries.single().run()
                    assertEquals(0, f.camera.count { it == "animate" })
                } else assertTrue(f.cameraRetries.isEmpty())
                f.balanced()
            }
        }
    }
}
