import { registerWebModule, NativeModule } from 'expo';

import { ReactNativePosBarcodeScannerModuleEvents } from './ReactNativePosBarcodeScanner.types';

class ReactNativePosBarcodeScannerModule extends NativeModule<ReactNativePosBarcodeScannerModuleEvents> {
  PI = Math.PI;
  async setValueAsync(value: string): Promise<void> {
    this.emit('onChange', { value });
  }
  hello() {
    return 'Hello world! 👋';
  }
}

export default registerWebModule(ReactNativePosBarcodeScannerModule, 'ReactNativePosBarcodeScannerModule');
