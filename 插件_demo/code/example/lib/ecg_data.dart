import 'package:flutter/material.dart';
import 'package:flutter_easyloading/flutter_easyloading.dart';
import 'package:yc_product_plugin/yc_product_plugin.dart';
import 'dart:async';

/**
 * 绘制背景格子
 *  粗线条 颜色、和细线条格子
 *
 */

class EcgDataWidget extends StatefulWidget {
  const EcgDataWidget({super.key});

  @override
  State<EcgDataWidget> createState() => _EcgDataWidgetState();
}

class _EcgDataWidgetState extends State<EcgDataWidget> {
  String _displayedText = "Result";

  // 定时器相关
  bool _timerStarted = false;
  Timer? _timer;
  int _remainingSeconds = 60;

  @override
  void initState() {
    super.initState();

    YcProductPlugin().onListening((event) {
      final ecgData = event[NativeEventType.deviceRealECGData];
      if (ecgData != null) {
        // debugPrint("实时ECG: ${ecgData.toString()}");
      }

      // final ppgData = event[NativeEventType.deviceRealECGData];
      // if (ppgData != null) {
      //   debugPrint("实时PPG: ${ppgData.toString()}");
      // }

      final bloodMap = event[NativeEventType.deviceRealBloodPressure];
      if (bloodMap != null) {
        debugPrint("实时血压: ${bloodMap.toString()}");
        setState(() {
          _displayedText = bloodMap.toString();
        });
      }
    });
  }

  @override
  Widget build(BuildContext context) {



    return Scaffold(
      appBar: AppBar(
        title: const Text("ECG"),
      ),
      body: getBody(),
    );
  }

  Widget getBody2() {

    final Size screenSize = MediaQuery.of(context).size;

    final double screenWidthInMm = screenSize.width * 25.4; // 屏幕宽度（英寸）转换为毫米
    final double screenHeightInMm = screenSize.height * 25.4; // 屏幕高度（英寸）转换为毫米
    final double screenWidthInPixel = screenSize.width;
    final double screenHeightInPixel = screenSize.height;
    final double mmToPixelRatioWidth = screenWidthInPixel / screenWidthInMm; // 每毫米对应的像素值（宽度）
    final double mmToPixelRatioHeight = screenHeightInPixel / screenHeightInMm; // 每毫米对应的像素值（高度）


    return Column(
      mainAxisAlignment: MainAxisAlignment.center,
      children: [
        Text('Screen Width: ${screenSize.width.toStringAsFixed(2)} pixels'),
        Text('Screen Height: ${screenSize.height.toStringAsFixed(2)} pixels'),
        const SizedBox(height: 10),
        Text('Screen Width: ${screenWidthInMm.toStringAsFixed(2)} mm'),
        Text('Screen Height: ${screenHeightInMm.toStringAsFixed(2)} mm'),
        const SizedBox(height: 10),
        Text('1mm corresponds to ${mmToPixelRatioWidth.toStringAsFixed(2)} pixels (width)'),
        Text('1mm corresponds to ${mmToPixelRatioHeight.toStringAsFixed(2)} pixels (height)'),
      ],
    );
  }

  /// 旧代码
  Widget getBody() {
    return Column(
      children: [
        Expanded(
          flex: 1,
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(16.0),
            child: Text(
              _displayedText,
              textAlign: TextAlign.left,
              style: const TextStyle(
                fontSize: 16.0,
              ),
            ),
          ),
        ),
        Expanded(
          flex: 3,
          child: Column(
            children: [
              TextButton(
                onPressed: () {

                  _timer?.cancel();

                  YcProductPlugin().startECGMeasurement().then((value) {

                    if (value?.statusCode == PluginState.succeed) {
                      EasyLoading.showSuccess("");
                      // final info = value?.data ;
                      // setState(() {
                      //   _displayedText = info.toString();
                      // });

                      _startTimer();

                    } else {
                      EasyLoading.showError("ECG failed");
                    }

                  });

                },
                child: const Text('Start ECG'),
              ),
            ],
          ),
        ),
      ],
    );
  }

  void _startTimer() {
    _timerStarted = true;
    _timer = Timer.periodic(const Duration(seconds: 1), (timer) {
      setState(() {
        if (_remainingSeconds > 0) {
          _remainingSeconds--;
        } else {
          _timer?.cancel();
          _timer = null;

          // 停止测量
          YcProductPlugin().stopECGMeasurement().then((value) {

            YcProductPlugin().getECGResult().then((value) {

              setState(() {

                PluginResponse info = value as PluginResponse;

                _displayedText = info.data.toString();

              });
            });
          });
        }
      });
    });
  }
}
