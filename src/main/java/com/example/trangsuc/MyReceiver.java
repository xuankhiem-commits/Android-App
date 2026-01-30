package com.example.trangsuc;

import android.app.Notification;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.telephony.TelephonyManager;

public class MyReceiver extends BroadcastReceiver {

    MyCustomDialog myCustomDialog;
    @Override
    public void onReceive(Context context, Intent intent) {
        myCustomDialog = new MyCustomDialog(context);
        String action = intent.getAction();
        //kiểm tra blutooth bật hay tắt

        if(action.equals(BluetoothAdapter.ACTION_STATE_CHANGED)) {
            int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
            if (state == BluetoothAdapter.STATE_ON) {
                //bluetooth bật
                myCustomDialog.ShowSuccessMessage("success","TB","Bluetooth đã bật ","ok");
            }else if(state == BluetoothAdapter.STATE_OFF){
                //bluetooth tắt
                myCustomDialog.ShowSuccessMessage("error","TB","Bluetooth đã tắt ","ok");
            }
        }
        else if(action.equals(Intent.ACTION_AIRPLANE_MODE_CHANGED)) {
            Boolean isArplanmode = intent.getBooleanExtra("state", false);
            if (isArplanmode)
                myCustomDialog.ShowSuccessMessage("success", "TB", "Máy bay  đã bật ", "ok");
            else
                myCustomDialog.ShowSuccessMessage("error", "TB", "Máy bay  đã tắt ", "ok");
        }
        else if(action.equals(WifiManager.NETWORK_STATE_CHANGED_ACTION)) {
            NetworkInfo networkInfo = intent.getParcelableExtra(WifiManager.EXTRA_NETWORK_INFO);
            if(networkInfo.isConnectedOrConnecting())
                myCustomDialog.ShowSuccessMessage("success", "TB", "Wifi đã bật ", "ok");
            else
                myCustomDialog.ShowSuccessMessage("error", "TB", "Wifi đã tắt ", "ok");

        }
        else if (action.equals(TelephonyManager.ACTION_PHONE_STATE_CHANGED)){
            Bundle extras = intent.getExtras();
            if(extras != null) {
                // lấy số dt ra
                String state = extras.getString(TelephonyManager.EXTRA_STATE);
                if (state.equals(TelephonyManager.EXTRA_STATE_RINGING)) {
                    String number = extras.getString(TelephonyManager.EXTRA_INCOMING_NUMBER);
                    myCustomDialog.ShowSuccessMessage("success,","TB",number+"Có cuộc gọi đến  ","ok");
                }

            }
            myCustomDialog.ShowSuccessMessage("success,","TB","Có cuộc gọi  ","ok");
        } else if (action.equals(Telephony.Sms.Intents.SMS_RECEIVED_ACTION)) {
            String format = intent.getStringExtra("format");
            Bundle extras = intent.getExtras();
            String tinnhan="";
            if (extras!=null){
                Object[] smsExtra = (Object[]) extras.get("pdus");
                for(int i=0; i<smsExtra.length; i++){
                    SmsMessage mes = SmsMessage.createFromPdu((byte[])smsExtra[i], format);
                    String body = mes.getMessageBody().toString();
                    String address = mes.getOriginatingAddress().toString();
                    tinnhan = "Tin nhắn từ : " + address + "\n nội dung: " + body;
                }
            }
            myCustomDialog.ShowSuccessMessage("success,","sms",tinnhan,"ok");
        }
    }
}