/**
 * Type definition for all events emitted by the ReactNativePosBarcodeScanner module.
 * 
 * This type is used internally by the module to define available events.
 */
export type ReactNativePosBarcodeScannerModuleEvents = {
  /**
   * Event emitted when a barcode is successfully scanned by the hardware scanner.
   * 
   * @event onBarcodeScanned
   * @param event - The barcode scan event containing the scanned barcode data
   */
  onBarcodeScanned: (event: BarcodeScanEvent) => void;
};

/**
 * Event object emitted when a barcode is successfully scanned.
 * 
 * This event is dispatched to all registered listeners via `addBarcodeScanListener()`.
 * 
 * @example
 * ```typescript
 * addBarcodeScanListener((event: BarcodeScanEvent) => {
 *   // event.barCode contains the scanned barcode string
 *   console.log('Scanned:', event.barCode);
 * });
 * ```
 */
export type BarcodeScanEvent = {
  /**
   * The scanned barcode string value.
   * 
   * This contains the actual barcode data read by the hardware scanner.
   * The format depends on the barcode type (EAN-13, UPC-A, Code 128, QR Code, etc.).
   * 
   * @example "1234567890123"
   * @example "https://example.com"
   */
  barCode: string;
};
