import { requireNativeView } from 'expo';
import * as React from 'react';

import { ReactNativePosBarcodeScannerViewProps } from './ReactNativePosBarcodeScanner.types';

const NativeView: React.ComponentType<ReactNativePosBarcodeScannerViewProps> =
  requireNativeView('ReactNativePosBarcodeScanner');

export default function ReactNativePosBarcodeScannerView(props: ReactNativePosBarcodeScannerViewProps) {
  return <NativeView {...props} />;
}
