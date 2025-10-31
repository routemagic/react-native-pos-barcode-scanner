// Reexport the native module. On web, it will be resolved to ReactNativePosBarcodeScannerModule.web.ts
// and on native platforms to ReactNativePosBarcodeScannerModule.ts
import ReactNativePosBarcodeScannerModule from "./ReactNativePosBarcodeScannerModule";
import { BarcodeScanEvent } from "./ReactNativePosBarcodeScanner.types";
import { EventSubscription } from "expo-modules-core";

/**
 * Starts a barcode scan session on the device's hardware barcode scanner.
 * 
 * The library automatically detects the device type and uses the appropriate scanning method:
 * - ScanManager for Unitech EA series (excluding EA520/EA630/EA660)
 * - Scan Intent for Unitech PA/HT/EA520/EA630/EA660, Zebra TC5/TC7, and k-touch TB series
 * - Chainway SDK for Chainway C66
 * 
 * @returns Promise that resolves to `true` if the scan started successfully, or `false` if:
 *   - The device is not supported
 *   - The hardware scanner is not available
 *   - The device is iOS (not supported)
 *   - An error occurred during initialization
 * 
 * @example
 * ```typescript
 * const success = await startScan();
 * if (success) {
 *   console.log('Barcode scan started');
 * } else {
 *   console.warn('Failed to start scan - device may not be supported');
 * }
 * ```
 * 
 * @example
 * ```typescript
 * // In a React component
 * const handleScan = async () => {
 *   try {
 *     const started = await startScan();
 *     if (!started) {
 *       Alert.alert('Error', 'Unable to start barcode scan');
 *     }
 *   } catch (error) {
 *     console.error('Error starting scan:', error);
 *   }
 * };
 * ```
 */
export async function startScan(): Promise<boolean> {
  return await ReactNativePosBarcodeScannerModule.startScan();
}

/**
 * Adds a listener for barcode scan events. 
 * 
 * This function should be called once when your component mounts to receive scanned barcode data.
 * The listener will be called whenever a barcode is successfully scanned by the hardware scanner.
 * 
 * **Important**: Remember to remove the listener when your component unmounts to prevent memory leaks.
 * 
 * @param listener - Callback function that receives the scanned barcode event. The event contains:
 *   - `barCode`: The scanned barcode string value
 * 
 * @returns An `EventSubscription` object with a `remove()` method that can be called to unsubscribe
 *   from barcode scan events.
 * 
 * @example
 * ```typescript
 * useEffect(() => {
 *   const subscription = addBarcodeScanListener((event) => {
 *     console.log('Barcode scanned:', event.barCode);
 *     setScannedBarcode(event.barCode);
 *   });
 * 
 *   // Cleanup: remove listener on unmount
 *   return () => {
 *     subscription.remove();
 *   };
 * }, []);
 * ```
 * 
 * @example
 * ```typescript
 * // Multiple listeners can be added
 * const subscription1 = addBarcodeScanListener((event) => {
 *   handleBarcodeScan(event.barCode);
 * });
 * 
 * const subscription2 = addBarcodeScanListener((event) => {
 *   logBarcode(event.barCode);
 * });
 * 
 * // Remove specific listener
 * subscription1.remove();
 * ```
 */
export function addBarcodeScanListener(
  listener: (event: BarcodeScanEvent) => void
): EventSubscription {
  return ReactNativePosBarcodeScannerModule.addListener(
    "onBarcodeScanned",
    listener
  );
}
