# WhiteSmoke OBD – brez refleksije v lastni kodi razen Bluetooth fallback (createRfcommSocket).
-keepclassmembers class android.bluetooth.BluetoothDevice { *** createRfcommSocket(int); }
# ime napake se lahko izpiše uporabniku (npr. SocketTimeoutException), zato ostane berljivo
-keepnames class * extends java.lang.Throwable
