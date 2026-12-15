package com.gokulcharan.wakebuddy
import android.content.*
class AlarmReceiver:BroadcastReceiver(){
    override fun onReceive(c:Context,i:Intent){
        val wait=Prefs.getInt(c,"waitMin",5)
        AlarmScheduler.scheduleEscalation(c,wait)
        val intent=Intent(c,RingActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        c.startActivity(intent)
    }
}
