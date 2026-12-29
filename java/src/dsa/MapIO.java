// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made IOException from Java so we can use it here.
import java.io.IOException;
// Borrow the ready-made ObjectInputStream from Java so we can use it here.
import java.io.ObjectInputStream;
// Borrow the ready-made ObjectOutputStream from Java so we can use it here.
import java.io.ObjectOutputStream;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;

// A helper for saving and loading maps (key to value pairs). final means it cannot be extended.
final class MapIO {
    // Private constructor: nobody should make a MapIO object.
    private MapIO() {
    // End of the method MapIO.
    }

    // Writes a map to a stream (a saved flow of data).
    static void write(ObjectOutputStream output, Map<?, ?> map) throws IOException {
        // Take a snapshot of all pairs as an array (row of boxes).
        Object[] entries = map.entrySet().toArray();
        // Write how many there are.
        output.writeInt(entries.length);
        // Loop (repeat) over each pair.
        for (Object item : entries) {
            // Treat the item as a key and value pair.
            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) item;
            // Write the key.
            output.writeObject(entry.getKey());
            // Write the value.
            output.writeObject(entry.getValue());
        // End of the loop.
        }
    // End of the method write.
    }

    // Silence a type warning.
    @SuppressWarnings("unchecked")
    // Reads pairs back into a map. K and V are generics, stand-ins for the key and value types.
    static <K, V> void read(ObjectInputStream input, Map<K, V> map) throws IOException, ClassNotFoundException {
        // Read how many pairs there are.
        int count = input.readInt();
        // Repeat that many times.
        for (int i = 0; i < count; i++) {
            // Read a key.
            K key = (K) input.readObject();
            // Read its value.
            V value = (V) input.readObject();
            // Put the pair into the map.
            map.put(key, value);
        // End of the loop.
        }
    // End of the method read.
    }
// End of the class MapIO.
}
