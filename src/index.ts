// Reexport the native module. On web, it will be resolved to ReactNativePosBarcodeScannerModule.web.ts
// and on native platforms to ReactNativePosBarcodeScannerModule.ts
export { default } from './ReactNativePosBarcodeScannerModule';
export { default as ReactNativePosBarcodeScannerView } from './ReactNativePosBarcodeScannerView';
export * from  './ReactNativePosBarcodeScanner.types';
