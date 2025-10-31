import { useEffect, useState } from "react";
import { startScan, addBarcodeScanListener } from "react-native-pos-barcode-scanner";
import { Button, SafeAreaView, ScrollView, Text, View, Alert } from "react-native";

export default function App() {
  const [barcode, setBarcode] = useState<string>("");
  const [isScanning, setIsScanning] = useState<boolean>(false);

  // Set up barcode scan listener when component mounts
  useEffect(() => {
    const subscription = addBarcodeScanListener((event) => {
      setBarcode(event.barCode);
      setIsScanning(false);
      console.log("Barcode scanned:", event.barCode);
    });

    // Cleanup: remove listener when component unmounts to prevent memory leaks
    return () => {
      subscription.remove();
    };
  }, []);

  // Handle scan button press with proper error handling
  const handleStartScan = async () => {
    try {
      setIsScanning(true);
      const success = await startScan();
      if (!success) {
        setIsScanning(false);
        Alert.alert(
          "Scan Failed",
          "Unable to start barcode scan. This device may not be supported or the scanner may not be available."
        );
      }
    } catch (error) {
      setIsScanning(false);
      console.error("Error starting scan:", error);
      Alert.alert("Error", "An error occurred while starting the scan.");
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <ScrollView style={styles.container}>
        <Text style={styles.header}>POS Barcode Scanner Example</Text>
        <Group name="Start scanning">
          <Button
            title={isScanning ? "Scanning..." : "Start scan"}
            onPress={handleStartScan}
            disabled={isScanning}
          />
        </Group>
        <Group name="Scanned barcode">
          <Text style={styles.barcodeText}>
            {barcode || "No barcode scanned yet"}
          </Text>
        </Group>
      </ScrollView>
    </SafeAreaView>
  );
}

function Group(props: { name: string; children: React.ReactNode }) {
  return (
    <View style={styles.group}>
      <Text style={styles.groupHeader}>{props.name}</Text>
      {props.children}
    </View>
  );
}

const styles = {
  header: {
    fontSize: 30,
    margin: 20,
  },
  groupHeader: {
    fontSize: 20,
    marginBottom: 20,
  },
  group: {
    margin: 20,
    backgroundColor: "#fff",
    borderRadius: 10,
    padding: 20,
  },
  container: {
    flex: 1,
    backgroundColor: "#eee",
  },
  barcodeText: {
    fontSize: 16,
    fontFamily: "monospace",
    color: "#333",
  },
};
