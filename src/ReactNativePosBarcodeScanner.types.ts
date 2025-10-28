export type OnLoadEventPayload = {
  url: string;
};

export type ReactNativePosBarcodeScannerModuleEvents = {
  onChange: (params: ChangeEventPayload) => void;
};

export type ChangeEventPayload = {
  value: string;
};
