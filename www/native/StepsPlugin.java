package com.ascend.app;
import android.Manifest;
import android.content.Context;
import android.hardware.*;
import android.os.*;
import com.getcapacitor.*;
import com.getcapacitor.annotation.*;
@CapacitorPlugin(name="Steps",permissions={@Permission(alias="steps",strings={Manifest.permission.ACTIVITY_RECOGNITION})})
public class StepsPlugin extends Plugin {
  @PluginMethod public void read(PluginCall call){
    if(Build.VERSION.SDK_INT>=29 && getPermissionState("steps")!=PermissionState.GRANTED) requestPermissionForAlias("steps",call,"done");
    else sense(call);
  }
  @PermissionCallback private void done(PluginCall call){
    if(getPermissionState("steps")==PermissionState.GRANTED) sense(call); else call.reject("Permission denied");
  }
  private void sense(PluginCall call){
    SensorManager sm=(SensorManager)getContext().getSystemService(Context.SENSOR_SERVICE);
    Sensor s=sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
    if(s==null){call.reject("No step sensor on this phone");return;}
    Handler h=new Handler(Looper.getMainLooper());
    SensorEventListener l=new SensorEventListener(){
      boolean sent;
      public void onSensorChanged(SensorEvent e){
        if(sent)return; sent=true;
        sm.unregisterListener(this); h.removeCallbacksAndMessages(null);
        JSObject o=new JSObject(); o.put("total",(double)e.values[0]); call.resolve(o);
      }
      public void onAccuracyChanged(Sensor x,int a){}
    };
    sm.registerListener(l,s,SensorManager.SENSOR_DELAY_NORMAL,h);
    h.postDelayed(()->{sm.unregisterListener(l);call.reject("No reading yet. Walk a few steps and try again.");},8000);
  }
}
