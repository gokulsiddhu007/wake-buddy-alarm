package com.gokulcharan.wakebuddy
import android.content.*
class BootReceiver:BroadcastReceiver(){
    override fun onReceive(c:Context,i:Intent){
        val t=Prefs.getLong(c,"triggerAt")
        if(t>System.currentTimeMillis()) AlarmScheduler.schedule(c,t)
    }
}
