# WhiteSmoke OBD – brez refleksije v lastni kodi razen Bluetooth fallback (createRfcommSocket).
-keepclassmembers class android.bluetooth.BluetoothDevice { *** createRfcommSocket(int); }
