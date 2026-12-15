package com.gokulcharan.wakebuddy
import android.app.*
import android.content.*
import android.os.Build
object AlarmScheduler {
    const val REQ_ALARM=1001; const val REQ_ESCALATE=1002
    fun schedule(c:Context, triggerAt:Long){
        val am=c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi=PendingIntent.getBroadcast(c,REQ_ALARM,Intent(c,AlarmReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val show=PendingIntent.getActivity(c,0,Intent(c,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt,show),pi)
        Prefs.putLong(c,"triggerAt",triggerAt)
    }
    fun scheduleEscalation(c:Context, minutes:Int){
        val am=c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi=PendingIntent.getBroadcast(c,REQ_ESCALATE,Intent(c,EscalateReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,System.currentTimeMillis()+minutes*60_000L,pi)
    }
    fun cancelEscalation(c:Context){
        val am=c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi=PendingIntent.getBroadcast(c,REQ_ESCALATE,Intent(c,EscalateReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.cancel(pi)
    }
    fun cancelAlarm(c:Context){
        val am=c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi=PendingIntent.getBroadcast(c,REQ_ALARM,Intent(c,AlarmReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.cancel(pi); cancelEscalation(c); Prefs.putLong(c,"triggerAt",0)
    }
}
