package com.example.yc_product_plugin;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import androidx.annotation.NonNull;

import io.flutter.plugin.common.MethodChannel;

import com.jieli.jl_rcsp.task.SimpleTaskListener;
import com.jieli.jl_rcsp.task.contacts.DeviceContacts;
import com.jieli.jl_rcsp.task.contacts.UpdateContactsTask;
import com.yucheng.ycbtsdk.Constants;
import com.yucheng.ycbtsdk.YCBTClient;
import com.yucheng.ycbtsdk.bean.ContactsBean;
import com.yucheng.ycbtsdk.jl.WatchManager;
import com.yucheng.ycbtsdk.response.BleDataResponse;
import com.yucheng.ycbtsdk.response.BleRealDataResponse;
import com.yucheng.ycbtsdk.utils.ByteUtil;
import com.yucheng.ycbtsdk.utils.LogToFileUtils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;

public class YcProductPluginLogger {

    /**
     * 获取日志文件
     *
     * @param arguments
     * @param result
     */
    public static void getLogFilePath(Context context, Object arguments, @NonNull MethodChannel.Result result) {
        File logFile = LogToFileUtils.getLogFile("yclogs.txt");
        if(logFile.getPath().isEmpty()){
            HashMap map = new HashMap();
            map.put("code", YcProductPluginFlutterType.PluginState.failed);
            map.put("data", "");
            result.success(map);
        }else{
            HashMap map = new HashMap();
            map.put("code", YcProductPluginFlutterType.PluginState.succeed);
            map.put("data", logFile.getPath());
            result.success(map);
        }

    }

    /**
     * 获取杰理日志文件
     *
     * @param arguments
     * @param result
     */
    public static void getJLDeviceLogFilePath(Context context, Object arguments, @NonNull MethodChannel.Result result) {

        // 日志名称
        // 安卓+设备类型+mac地址+固件版本号+yclogs
        // 安卓+设备类型+mac地址+固件版本号+杰理
        // 安卓+设备类型+mac地址+固件版本号
        String lastBindDeviceMac = YCBTClient.getLastBindDeviceMac();
        String bindDeviceVersion = YCBTClient.getBindDeviceVersion();
        String macStr = lastBindDeviceMac.replace(":", "");
        String[] split = bindDeviceVersion.split("\\.");
        String type = (String) YCBTClient.readDeviceInfo(com.yucheng.ycbtsdk.Constants.FunctionConstant.DEVICETYPE);

        String name = "Android_" + type + "_" + macStr + "_" + split[0] + "@" + split[1];

        File ycfile = LogToFileUtils.getLogFile(name + "_yclogs.txt");// SDK日志文件

        String jlLogName = name;// 杰理日志名称

        WatchManager.getInstance().getLog(new BleDataResponse() {
            @Override
            public void onDataResponse(int code, float ratio, HashMap resultMap) {
                if (code == 0) {
                    if (resultMap != null && resultMap.containsKey("size")) {
                        int size = (int) resultMap.get("size");
                        byte[] data = (byte[]) resultMap.get("data");

                        String filePath = LogToFileUtils.writeJLLog(jlLogName, data);
                        HashMap map = new HashMap();
                        map.put("code", YcProductPluginFlutterType.PluginState.succeed);
                        map.put("data", filePath);
                        result.success(map);
                    }
                }else{
                    HashMap map = new HashMap();
                    map.put("code", YcProductPluginFlutterType.PluginState.failed);
                    map.put("data", "");
                    result.success(map);
                }
            }
        });
    }

    /**
     * 获取设备日志文件
     *
     * @param arguments
     * @param result
     */
    public static void getDeviceLogFilePath(Context context, Object arguments, @NonNull MethodChannel.Result result) {

        // 日志名称
        // 安卓+设备类型+mac地址+固件版本号+yclogs
        // 安卓+设备类型+mac地址+固件版本号+杰理
        // 安卓+设备类型+mac地址+固件版本号
        String lastBindDeviceMac = YCBTClient.getLastBindDeviceMac();
        String bindDeviceVersion = YCBTClient.getBindDeviceVersion();
        String macStr = lastBindDeviceMac.replace(":", "");
        String[] split = bindDeviceVersion.split("\\.");
        String type = (String) YCBTClient.readDeviceInfo(com.yucheng.ycbtsdk.Constants.FunctionConstant.DEVICETYPE);

        String name = "Android_" + type + "_" + macStr + "_" + split[0] + "@" + split[1];

        String deviceLogName = name + ".txt";// 设备日志
        String logFilePath = getLogFilePath(context);// 设备日志目录

        YCBTClient.getDeviceLog(0, new BleDataResponse() {
            @Override
            public void onDataResponse(int code, float ratio, HashMap resultMap) {

                if (code == Constants.CODE.Code_OK) {
                    Object one_data = resultMap.get("one_data");
                    if (one_data != null) {
                        String data = one_data.toString();
                        write(logFilePath, logFilePath + deviceLogName, data, true);
                    }

                    if (resultMap.containsKey("dataType")) {
                        int dataType = (int) resultMap.get("dataType");
                        if (Constants.DATATYPE.GetDeviceLog == dataType) {
//                            Logger.d("UploadFile upload=" + logFilePath + deviceLogName);
                            HashMap map = new HashMap();
                            map.put("code", YcProductPluginFlutterType.PluginState.succeed);
                            map.put("data", logFilePath + deviceLogName);
                            result.success(map);
                        }
                    }

                }else{
                    HashMap map = new HashMap();
                    map.put("code", YcProductPluginFlutterType.PluginState.failed);
                    map.put("data", "");
                    result.success(map);
                }
            }
        }, new BleRealDataResponse() {
            @Override
            public void onRealDataResponse(int dataType, HashMap dataMap) {

            }
        });
    }

    public static String getLogFilePath(Context mContext) {
        File file;
        // 判断是否有SD卡或者外部存储器
        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            // 有SD卡则使用SD - PS:没SD卡但是有外部存储器，会使用外部存储器
            // SD\Android\data\包名\files\Log\logs.txt
            file = new File(mContext.getExternalFilesDir("YCLog").getPath() + "/");
            //           Log.e(MY_TAG, " Storage " + file.getAbsolutePath());
        } else {
            // 没有SD卡或者外部存储器，使用内部存储器
            // \data\data\包名\files\Log\logs.txt
            file = new File(mContext.getFilesDir().getPath() + "/YCLog/");
            //           Log.e(MY_TAG, " 内部存储器 " + file.getAbsolutePath());
        }
        // 若目录不存在则创建目录
        if (!file.exists()) {
            file.mkdir();
        }
        return file.getAbsolutePath()+"/";
    }

    public static void write(String path,String fileName, String content, boolean cover) {
        String tag = "ShareUtil";
//        String path = getPPGFilePath(mContext);
//        String path = getSDPath(mContext);
//        Logger.d("chong----------filePath==" + path);

        File file = null;
        file = new File(path + fileName);
        if (!file.exists()) {
            File filePath = new File(file.getParent());
            if (!filePath.exists()) {
                filePath.mkdirs();
            }
            try {
                file.createNewFile();
            } catch (Exception e) {
                Log.e(tag, "create file(yc_file) failure !!! " + e.toString());
                return;
            }
        }
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(file, cover));
            bw.write(content);
            bw.write("\r\n");
            bw.flush();
        } catch (Exception e) {
            Log.e(tag, "Write failure !!! " + e.toString());
        }
    }


    /**
     * 清除SDK日志文件
     *
     * @param arguments
     * @param result
     */
    public static void clearSDKLog(Context context, Object arguments, @NonNull MethodChannel.Result result) {
        LogToFileUtils.clearLog();

        HashMap map = new HashMap();
        map.put("code", YcProductPluginFlutterType.PluginState.succeed);
        map.put("data", "");
        result.success(map);
    }

}
