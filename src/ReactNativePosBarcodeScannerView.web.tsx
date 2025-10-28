import * as React from 'react';

import { ReactNativePosBarcodeScannerViewProps } from './ReactNativePosBarcodeScanner.types';

export default function ReactNativePosBarcodeScannerView(props: ReactNativePosBarcodeScannerViewProps) {
  return (
    <div>
      <iframe
        style={{ flex: 1 }}
        src={props.url}
        onLoad={() => props.onLoad({ nativeEvent: { url: props.url } })}
      />
    </div>
  );
}
