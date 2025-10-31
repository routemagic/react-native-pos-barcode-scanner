# react-native-pos-barcode-scanner

[![npm version](https://img.shields.io/npm/v/react-native-pos-barcode-scanner.svg)](https://www.npmjs.com/package/react-native-pos-barcode-scanner)
[![license](https://img.shields.io/npm/l/react-native-pos-barcode-scanner.svg)](https://github.com/routemagic/react-native-pos-barcode-scanner/blob/main/LICENSE)

An Expo module that enables hardware barcode scanning support on Android POS (Point of Sale) devices. This library provides seamless integration with manufacturer-specific barcode scanner SDKs for various Android POS device brands.

## Features

- 🔍 **Hardware Barcode Scanning**: Direct integration with device hardware barcode scanners
- 📱 **Multi-Device Support**: Automatically detects and supports multiple POS device manufacturers
- 🎯 **Zero Configuration**: Automatic device detection - no manual setup required
- 🔄 **Event-Based API**: Listen for barcode scan events with a simple, React-friendly API
- 🛡️ **TypeScript Support**: Full TypeScript definitions included
- 📦 **Expo Compatible**: Works with both managed and bare React Native/Expo projects

## Platform Support

⚠️ **Android Only**: This library currently only supports Android devices with hardware barcode scanners. iOS implementation is a stub that always returns `false` when attempting to start a scan.

## Supported Devices

The library automatically detects your device and uses the appropriate scanning method. Supported devices include:

### ScanManager Method
- **Unitech EA series** (excluding EA520, EA630, EA660)
  - Example models: EA300, EA400, EA500, etc.

### Scan Intent Method
- **Unitech PA/HT series**
  - Example models: PA690, PA710, HT680, etc.
- **Unitech EA520/EA630/EA660**
- **Zebra TC5/TC7 series**
  - Example models: TC52, TC57, TC72, TC77, etc.
- **k-touch TB series**
  - Example models: TB7, TB10, etc.

### Chainway SDK Method
- **Chainway C66**

## Installation

### Expo Projects

This library works with both managed and bare Expo projects. Follow these steps:

#### 1. Install the package

```bash
npm install react-native-pos-barcode-scanner
# or
yarn add react-native-pos-barcode-scanner
# or
npx expo install react-native-pos-barcode-scanner
```

#### 2. Configure your app.json or app.config.js

Add the config plugin to your Expo configuration. The plugin automatically configures the required Android Maven repositories for the Chainway SDK.

**app.json:**
```json
{
  "expo": {
    "plugins": [
      "react-native-pos-barcode-scanner"
    ]
  }
}
```

**app.config.js:**
```javascript
export default {
  expo: {
    plugins: [
      "react-native-pos-barcode-scanner"
    ]
  }
};
```

**Note**: If Expo doesn't automatically detect the plugin, you can use the explicit path `"react-native-pos-barcode-scanner/app.plugin"` instead.

#### 3. Prebuild native code (if needed)

If you're using a **bare workflow** or building with **EAS Build**, you need to prebuild the native code:

```bash
npx expo prebuild
```

For **managed Expo projects** (Expo Go), the native code is built automatically when you build your app with EAS Build or when you run `npx expo run:android`.

#### 4. Install iOS dependencies (optional)

Even though iOS is not supported, you may need to install pods if you're building for iOS:

```bash
cd ios && pod install && cd ..
```

Or if using Expo:

```bash
npx pod-install
```

#### 5. Run your app

```bash
# For Android
npx expo run:android

# For iOS (will return false when scanning)
npx expo run:ios
```

**Note for Expo Go**: This library requires custom native code and **does not work with Expo Go**. You must use a development build or EAS Build.

### Bare React Native Projects

For bare React Native projects, ensure you have [installed and configured the `expo` package](https://docs.expo.dev/bare/installing-expo-modules/) before continuing.

#### 1. Install the package

```bash
npm install react-native-pos-barcode-scanner
# or
yarn add react-native-pos-barcode-scanner
```

#### 2. Configure for Android

The library uses a config plugin to automatically configure the required Maven repositories. If you're using Expo, the configuration is handled automatically. For bare React Native projects, ensure your `android/build.gradle` includes the following repository:

```gradle
allprojects {
    repositories {
        // ... other repositories
        maven {
            url "https://gitlab.com/api/v4/projects/46939767/packages/maven"
        }
    }
}
```

The library includes the following dependencies:
- Chainway SDK (from GitLab Maven repository)
- Unitech Platform SDK (included as JAR)
- AndroidX AppCompat

#### 3. Configure for iOS

Run `npx pod-install` after installing the npm package. Note that iOS is not supported and will return `false` when attempting to start a scan.

## Usage

### Basic Example

```typescript
import { useEffect, useState } from 'react';
import { View, Text, Button } from 'react-native';
import { startScan, addBarcodeScanListener } from 'react-native-pos-barcode-scanner';

export default function BarcodeScannerExample() {
  const [scannedBarcode, setScannedBarcode] = useState<string>('');

  useEffect(() => {
    // Set up barcode scan listener
    const subscription = addBarcodeScanListener((event) => {
      console.log('Barcode scanned:', event.barCode);
      setScannedBarcode(event.barCode);
    });

    // Cleanup listener on unmount
    return () => {
      subscription.remove();
    };
  }, []);

  const handleStartScan = async () => {
    const success = await startScan();
    if (!success) {
      console.warn('Failed to start barcode scan');
    }
  };

  return (
    <View>
      <Button title="Start Scan" onPress={handleStartScan} />
      <Text>Scanned Barcode: {scannedBarcode}</Text>
    </View>
  );
}
```

### Advanced Example with Error Handling

```typescript
import { useEffect, useState } from 'react';
import { startScan, addBarcodeScanListener, BarcodeScanEvent } from 'react-native-pos-barcode-scanner';

export default function AdvancedScanner() {
  const [barcodes, setBarcodes] = useState<string[]>([]);
  const [isScanning, setIsScanning] = useState(false);

  useEffect(() => {
    const subscription = addBarcodeScanListener((event: BarcodeScanEvent) => {
      // Handle scanned barcode
      setBarcodes(prev => [...prev, event.barCode]);
      setIsScanning(false);
    });

    return () => {
      subscription.remove();
    };
  }, []);

  const handleScan = async () => {
    try {
      setIsScanning(true);
      const success = await startScan();
      if (!success) {
        console.error('Unable to start scan. Device may not be supported.');
        setIsScanning(false);
      }
    } catch (error) {
      console.error('Error starting scan:', error);
      setIsScanning(false);
    }
  };

  return (
    // Your UI components
  );
}
```

## API Reference

### `startScan()`

Starts a barcode scan session. The method automatically detects the device type and uses the appropriate scanning mechanism.

**Returns:** `Promise<boolean>`
- `true` if the scan started successfully
- `false` if the scan failed to start (e.g., unsupported device, scanner not available)

**Example:**
```typescript
const success = await startScan();
if (success) {
  console.log('Scan started');
} else {
  console.log('Failed to start scan');
}
```

### `addBarcodeScanListener(listener)`

Adds a listener for barcode scan events. Call this once when your component mounts to receive scanned barcode data.

**Parameters:**
- `listener: (event: BarcodeScanEvent) => void` - Callback function that receives the scanned barcode

**Returns:** `EventSubscription` - An object with a `remove()` method to unsubscribe

**Event Structure:**
```typescript
type BarcodeScanEvent = {
  barCode: string; // The scanned barcode string
};
```

**Example:**
```typescript
const subscription = addBarcodeScanListener((event) => {
  console.log('Scanned:', event.barCode);
});

// Later, to remove the listener:
subscription.remove();
```

### Types

```typescript
type BarcodeScanEvent = {
  barCode: string;
};
```

## How It Works

The library automatically detects your device manufacturer and model, then initializes the appropriate scanning method:

1. **Device Detection**: On module initialization, the library checks the device manufacturer and model
2. **Method Selection**: Based on the detection, it chooses one of three methods:
   - **ScanManager**: Direct SDK integration for Unitech EA series
   - **Scan Intent**: Broadcast receiver for Unitech PA/HT/EA520/EA630/EA660, Zebra, and k-touch devices
   - **Chainway SDK**: Direct SDK integration for Chainway C66
3. **Event Emission**: Scanned barcodes are emitted as events that your React Native code can listen to

No manual configuration is required - the library handles everything automatically.

## Troubleshooting

### Scan not starting

- **Check device compatibility**: Ensure your device is in the [supported devices list](#supported-devices)
- **Verify hardware**: Make sure the device has a hardware barcode scanner
- **Check permissions**: Some devices may require specific permissions (check device manufacturer documentation)
- **Restart the app**: The scanner initializes on module creation, try restarting the app

### Barcode events not received

- **Verify listener setup**: Ensure `addBarcodeScanListener` is called before `startScan`
- **Check cleanup**: Make sure you're not removing the listener prematurely
- **Activity context**: For Intent-based scanners, ensure the app has an active Activity

### Zebra DataWedge issues

- **Profile configuration**: The library automatically creates a DataWedge profile named "ReactNativePosBarcodeScanner"
- **DataWedge version**: Ensure DataWedge is installed and updated on your Zebra device
- **App association**: Verify that DataWedge has associated your app with the profile

### Unitech Scanner Service issues

- **Service availability**: Ensure the Unitech Scanner Service is running on the device
- **Settings**: The library automatically configures scanner settings on initialization

## Limitations

- **iOS Support**: iOS is not supported. The `startScan()` function will always return `false` on iOS devices.
- **Device-Specific**: Only works on specific Android POS devices with hardware barcode scanners. Regular Android phones are not supported.
- **Manufacturer SDKs**: Requires manufacturer-specific SDKs and services to be present on the device.
- **Zebra DataWedge**: Requires DataWedge to be installed and configured on Zebra devices.

## Contributing

Contributions are very welcome! Please refer to guidelines described in the [contributing guide](https://github.com/expo/expo#contributing).

When contributing:
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

Please ensure your code follows the existing code style and includes appropriate documentation.

## License

MIT

## Repository

- **GitHub**: [https://github.com/routemagic/react-native-pos-barcode-scanner](https://github.com/routemagic/react-native-pos-barcode-scanner)
- **Issues**: [https://github.com/routemagic/react-native-pos-barcode-scanner/issues](https://github.com/routemagic/react-native-pos-barcode-scanner/issues)
