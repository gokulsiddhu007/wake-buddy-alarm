package com.gokulcharan.wakebuddy
import android.app.*
import android.content.*
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
class EscalateReceiver:BroadcastReceiver(){
    override fun onReceive(c:Context,i:Intent){
        if(Prefs.get(c,"ringing")!="1") return
        val friend=Prefs.get(c,"friendName","my friend")
        val number=Prefs.get(c,"friendNumber")
        val me=Prefs.get(c,"myName","I")
        val msg="Wake Buddy alert: $me did not snooze or switch off the alarm. Please call and wake them up!"
        var sent=false
        if(number.isNotBlank()){
            try{ val sms=c.getSystemService(SmsManager::class.java); sms.sendTextMessage(number,null,msg,null,null); sent=true }catch(e:Exception){}
        }
        val nm=c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("alerts","Alerts",NotificationManager.IMPORTANCE_HIGH))
        val n=NotificationCompat.Builder(c,"alerts").setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(if(sent)"Alert sent to $friend" else "Could not SMS $friend")
            .setContentText(if(sent)msg else "Check SMS permission and friend number.").setAutoCancel(true).build()
        nm.notify(2001,n)
        Prefs.put(c,"lastAlert",System.currentTimeMillis().toString())
    }
}
