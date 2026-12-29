// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made AbstractList from Java so we can use it here.
import java.util.AbstractList;
// Borrow the ready-made AbstractMap from Java so we can use it here.
import java.util.AbstractMap;
// Borrow the ready-made AbstractSet from Java so we can use it here.
import java.util.AbstractSet;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made Comparator from Java so we can use it here.
import java.util.Comparator;
// Borrow the ready-made Enumeration from Java so we can use it here.
import java.util.Enumeration;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made List from Java so we can use it here.
import java.util.List;
// Borrow the ready-made ListIterator from Java so we can use it here.
import java.util.ListIterator;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made RandomAccess from Java so we can use it here.
import java.util.RandomAccess;
// Borrow the ready-made Set from Java so we can use it here.
import java.util.Set;
// Borrow the ready-made Spliterator from Java so we can use it here.
import java.util.Spliterator;
// Borrow the ready-made BiConsumer from Java so we can use it here.
import java.util.function.BiConsumer;
// Borrow the ready-made BiFunction from Java so we can use it here.
import java.util.function.BiFunction;
// Borrow the ready-made Consumer from Java so we can use it here.
import java.util.function.Consumer;
// Borrow the ready-made Function from Java so we can use it here.
import java.util.function.Function;
// Borrow the ready-made Predicate from Java so we can use it here.
import java.util.function.Predicate;
// Borrow the ready-made UnaryOperator from Java so we can use it here.
import java.util.function.UnaryOperator;
// Borrow the ready-made Stream from Java so we can use it here.
import java.util.stream.Stream;

// A class (a blueprint for code) full of handy helpers for collections (groups of things); "final" means no class can extend it.
public final class Collections {
    // A private constructor: nobody can make a Collections object, you only use its helpers directly.
    private Collections() {
    // End of the method Collections.
    }

    // Sort a list (ordered group) in its natural order; <T> is a generic, meaning "any type", here one that can compare itself.
    public static <T extends Comparable<? super T>> void sort(List<T> list) {
        // Pass the job to the other sort, using null to mean "natural order".
        sort(list, null);
    // End of the method sort.
    }

    // Tell Java not to warn us about an unchecked type change below.
    @SuppressWarnings("unchecked")
    // Sort a list using a comparator (a rule that says which of two items comes first).
    public static <T> void sort(List<T> list, Comparator<? super T> comparator) {
        // Copy the list items into an array (a row of numbered boxes).
        Object[] values = list.toArray();
        // Sort that array with our rule.
        Arrays.sort((T[]) values, comparator);
        // Get a list iterator (a finger that walks the list and can replace items).
        ListIterator<T> iterator = list.listIterator();
        // Go through the sorted values one by one (a loop repeats steps).
        for (Object value : values) {
            // Move the finger to the next spot in the list.
            iterator.next();
            // Overwrite that spot with the next sorted value.
            iterator.set((T) value);
        // End of the loop.
        }
    // End of the method sort.
    }

    // Find a key in an already sorted list by halving the search area again and again.
    public static <T> int binarySearch(List<? extends Comparable<? super T>> list, T key) {
        // The lowest position that could still hold the key.
        int low = 0;
        // The highest position that could still hold the key.
        int high = list.size() - 1;
        // Keep searching while there is at least one spot left.
        while (low <= high) {
            // Pick the middle spot; >>> 1 halves the sum safely even if it gets very big.
            int middle = (low + high) >>> 1;
            // Compare the middle item with the key: negative means smaller, positive means bigger.
            int comparison = list.get(middle).compareTo(key);
            // Is the middle item too small?
            if (comparison < 0) {
                // Then search only to the right of it.
                low = middle + 1;
            // Otherwise, is the middle item too big?
            } else if (comparison > 0) {
                // Then search only to the left of it.
                high = middle - 1;
            // Otherwise the middle item matches.
            } else {
                // Return the position where we found it.
                return middle;
            // End of the else block.
            }
        // End of the loop.
        }
        // Not found: return a negative number that tells where the key could be inserted.
        return -(low + 1);
    // End of the method binarySearch.
    }

    // Same halving search, but using a comparator rule.
    public static <T> int binarySearch(List<? extends T> list, T key, Comparator<? super T> comparator) {
        // Use the given rule, or natural order if none was given.
        Comparator<? super T> ordering = comparator != null ? comparator : naturalOrdering();
        // The lowest position still possible.
        int low = 0;
        // The highest position still possible.
        int high = list.size() - 1;
        // Keep searching while some spots remain.
        while (low <= high) {
            // Pick the middle spot.
            int middle = (low + high) >>> 1;
            // Compare the middle item with the key using the rule.
            int comparison = ordering.compare(list.get(middle), key);
            // Is the middle item before the key?
            if (comparison < 0) {
                // Search the right half.
                low = middle + 1;
            // Otherwise, is the middle item after the key?
            } else if (comparison > 0) {
                // Search the left half.
                high = middle - 1;
            // Otherwise it is a match.
            } else {
                // Return its position.
                return middle;
            // End of the else block.
            }
        // End of the loop.
        }
        // Not found: the negative result shows where it could be inserted.
        return -(low + 1);
    // End of the method binarySearch.
    }

    // Flip the list so the last item comes first; ? means a list of any type.
    public static void reverse(List<?> list) {
        // Walk two positions from both ends toward the middle.
        for (int low = 0, high = list.size() - 1; low < high; low++, high--) {
            // Swap the two items.
            swap(list, low, high);
        // End of the loop.
        }
    // End of the method reverse.
    }

    // Mix the list into a random order.
    public static void shuffle(List<?> list) {
        // Make a new random number maker and use it.
        shuffle(list, new java.util.Random());
    // End of the method shuffle.
    }

    // Mix the list using the given random number maker.
    public static void shuffle(List<?> list, java.util.Random random) {
        // Go from the last position down to the second.
        for (int i = list.size() - 1; i > 0; i--) {
            // Swap this item with a random one at or before it.
            swap(list, i, random.nextInt(i + 1));
        // End of the loop.
        }
    // End of the method shuffle.
    }

    // Tell Java not to warn about the type change below.
    @SuppressWarnings("unchecked")
    // Exchange the items at two positions.
    public static void swap(List<?> list, int first, int second) {
        // Treat the list as a list of plain objects so we can put items back into it.
        List<Object> target = (List<Object>) list;
        // Put the first item into the second spot, and put what was there into the first spot.
        target.set(first, target.set(second, target.get(first)));
    // End of the method swap.
    }

    // Replace every item in the list with the same value.
    public static <T> void fill(List<? super T> list, T value) {
        // Walk through the list with a list iterator, while there is a next item.
        for (ListIterator<? super T> iterator = list.listIterator(); iterator.hasNext();) {
            // Step onto the next item.
            iterator.next();
            // Replace it with the value.
            iterator.set(value);
        // End of the loop.
        }
    // End of the method fill.
    }

    // Copy items from the source list over the start of the destination list.
    public static <T> void copy(List<? super T> destination, List<? extends T> source) {
        // Is the source longer than the destination?
        if (source.size() > destination.size()) {
            // Stop with an error, because the items would not fit.
            throw new IndexOutOfBoundsException("Source does not fit in destination");
        // End of the if block.
        }
        // Get a finger to walk the destination list.
        ListIterator<? super T> iterator = destination.listIterator();
        // Take each source item in turn.
        for (T value : source) {
            // Move to the next destination spot.
            iterator.next();
            // Write the source item there.
            iterator.set(value);
        // End of the loop.
        }
    // End of the method copy.
    }

    // Slide all items around in a circle by "distance" steps.
    public static void rotate(List<?> list, int distance) {
        // Remember how many items there are.
        int size = list.size();
        // Is the list empty?
        if (size == 0) {
            // Then there is nothing to do.
            return;
        // End of the if block.
        }
        // Turn the distance into a number from 0 to size-1, even if it was negative.
        int shift = Math.floorMod(distance, size);
        // Would the items end up where they started?
        if (shift == 0) {
            // Then stop early.
            return;
        // End of the if block.
        }
        // Trick step 1: flip the whole list.
        reverse(list);
        // Step 2: flip the first "shift" items back.
        reverse(list.subList(0, shift));
        // Step 3: flip the rest back; now the list is rotated.
        reverse(list.subList(shift, size));
    // End of the method rotate.
    }

    // Change every item equal to oldValue into newValue.
    public static <T> boolean replaceAll(List<T> list, T oldValue, T newValue) {
        // Remember whether we changed anything.
        boolean replaced = false;
        // Walk through the list.
        for (ListIterator<T> iterator = list.listIterator(); iterator.hasNext();) {
            // Is this item equal to the old value? (Works even with null, meaning "nothing".)
            if (Objects.equals(iterator.next(), oldValue)) {
                // Replace it with the new value.
                iterator.set(newValue);
                // Note that a change happened.
                replaced = true;
            // End of the if block.
            }
        // End of the loop.
        }
        // Tell the caller whether anything changed.
        return replaced;
    // End of the method replaceAll.
    }

    // Find where the small list "target" first appears inside "source".
    public static int indexOfSubList(List<?> source, List<?> target) {
        // Try every starting position where the target could still fit.
        for (int i = 0; i <= source.size() - target.size(); i++) {
            // Does this slice of the source equal the target?
            if (source.subList(i, i + target.size()).equals(target)) {
                // Yes: return where it starts.
                return i;
            // End of the if block.
            }
        // End of the loop.
        }
        // -1 means "not found".
        return -1;
    // End of the method indexOfSubList.
    }

    // Find where target appears for the last time inside source.
    public static int lastIndexOfSubList(List<?> source, List<?> target) {
        // Try starting positions from the end going backwards.
        for (int i = source.size() - target.size(); i >= 0; i--) {
            // Does this slice match the target?
            if (source.subList(i, i + target.size()).equals(target)) {
                // Return where that match starts.
                return i;
            // End of the if block.
            }
        // End of the loop.
        }
        // -1 means "not found".
        return -1;
    // End of the method lastIndexOfSubList.
    }

    // Find the smallest item in natural order.
    public static <T extends Object & Comparable<? super T>> T min(Collection<? extends T> collection) {
        // Use the other min with no custom rule.
        return min(collection, null);
    // End of the method min.
    }

    // Find the smallest item using a rule.
    public static <T> T min(Collection<? extends T> collection, Comparator<? super T> comparator) {
        // Use the given rule, or natural order.
        Comparator<? super T> ordering = comparator != null ? comparator : naturalOrdering();
        // An iterator walks the items one at a time.
        Iterator<? extends T> iterator = collection.iterator();
        // Start by saying the first item is the smallest (an empty collection causes an error).
        T best = iterator.next();
        // While there are more items...
        while (iterator.hasNext()) {
            // Take the next one.
            T value = iterator.next();
            // Is it smaller than the best so far?
            if (ordering.compare(value, best) < 0) {
                // Then it becomes the new best.
                best = value;
            // End of the if block.
            }
        // End of the loop.
        }
        // Give back the smallest.
        return best;
    // End of the method min.
    }

    // Find the biggest item in natural order.
    public static <T extends Object & Comparable<? super T>> T max(Collection<? extends T> collection) {
        // Use the other max with no custom rule.
        return max(collection, null);
    // End of the method max.
    }

    // Find the biggest item using a rule.
    public static <T> T max(Collection<? extends T> collection, Comparator<? super T> comparator) {
        // Use the given rule, or natural order.
        Comparator<? super T> ordering = comparator != null ? comparator : naturalOrdering();
        // Get an iterator to walk the items.
        Iterator<? extends T> iterator = collection.iterator();
        // Start with the first item as the biggest (an empty collection causes an error).
        T best = iterator.next();
        // While there are more items...
        while (iterator.hasNext()) {
            // Take the next one.
            T value = iterator.next();
            // Is it bigger than the best so far?
            if (ordering.compare(value, best) > 0) {
                // Then it becomes the new best.
                best = value;
            // End of the if block.
            }
        // End of the loop.
        }
        // Give back the biggest.
        return best;
    // End of the method max.
    }

    // Count how many times a value appears.
    public static int frequency(Collection<?> collection, Object value) {
        // Start the count at zero.
        int count = 0;
        // Look at every item.
        for (Object element : collection) {
            // Is it equal to the value we want?
            if (Objects.equals(element, value)) {
                // Add one to the count.
                count++;
            // End of the if block.
            }
        // End of the loop.
        }
        // Give back the total.
        return count;
    // End of the method frequency.
    }

    // Answer true if the two groups share no items.
    public static boolean disjoint(Collection<?> first, Collection<?> second) {
        // At first, plan to walk through the first group...
        Collection<?> probe = first;
        // ...and to look things up in the second.
        Collection<?> lookup = second;
        // Swap the jobs if the first is a set (fast lookup), or neither rule applies and the first is bigger.
        if (first instanceof Set<?> || !(second instanceof Set<?>) && first.size() > second.size()) {
            // Walk the second group instead.
            probe = second;
            // Look things up in the first group.
            lookup = first;
        // End of the if block.
        }
        // Check each item of the walked group.
        for (Object element : probe) {
            // Is it also in the other group?
            if (lookup.contains(element)) {
                // Then they share something, so answer false.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // No shared item was found.
        return true;
    // End of the method disjoint.
    }

    // Tell Java this "any number of items" method is safe.
    @SafeVarargs
    // Add several items at once; T... means you can pass as many as you like.
    public static <T> boolean addAll(Collection<? super T> collection, T... elements) {
        // Remember whether the collection changed.
        boolean changed = false;
        // Take each item.
        for (T element : elements) {
            // Add it, and keep "changed" true if any add worked.
            changed |= collection.add(element);
        // End of the loop.
        }
        // Say whether anything was added.
        return changed;
    // End of the method addAll.
    }

    // Make a read-only list that looks like one value repeated "count" times.
    public static <T> List<T> nCopies(int count, T value) {
        // A negative count makes no sense.
        if (count < 0) {
            // So stop with an error.
            throw new IllegalArgumentException("Negative count: " + count);
        // End of the if block.
        }
        // Create the special list; it stores the value only once.
        return new Copies<>(count, value);
    // End of the method nCopies.
    }

    // Tell Java not to warn about the type change.
    @SuppressWarnings("unchecked")
    // Give a rule that sorts from biggest to smallest.
    public static <T> Comparator<T> reverseOrder() {
        // Use Java's ready-made reverse rule.
        return (Comparator<T>) Comparator.reverseOrder();
    // End of the method reverseOrder.
    }

    // Give the opposite of a given rule.
    public static <T> Comparator<T> reverseOrder(Comparator<T> comparator) {
        // If there is no rule, reverse natural order; otherwise flip the rule.
        return comparator == null ? reverseOrder() : comparator.reversed();
    // End of the method reverseOrder.
    }

    // Wrap a collection as an Enumeration (an old-style way of walking items).
    public static <T> Enumeration<T> enumeration(Collection<T> collection) {
        // Get an iterator over the collection.
        Iterator<T> iterator = collection.iterator();
        // Build the Enumeration object right here.
        return new Enumeration<T>() {
            // This replaces a method the Enumeration promises to have.
            @Override
            // Is there another item?
            public boolean hasMoreElements() {
                // Ask the iterator.
                return iterator.hasNext();
            // End of the method hasMoreElements.
            }

            // This replaces a promised method.
            @Override
            // Give the next item.
            public T nextElement() {
                // Ask the iterator for it.
                return iterator.next();
            // End of the method nextElement.
            }
        // End of this small class that was written in place.
        };
    // End of the method enumeration.
    }

    // Turn an Enumeration into an ArrayList (a growable list).
    public static <T> java.util.ArrayList<T> list(Enumeration<T> enumeration) {
        // Make an empty list to fill.
        java.util.ArrayList<T> result = new java.util.ArrayList<>();
        // While there are more items...
        while (enumeration.hasMoreElements()) {
            // Add the next one to the list.
            result.add(enumeration.nextElement());
        // End of the loop.
        }
        // Give back the filled list.
        return result;
    // End of the method list.
    }

    // Give an iterator that has nothing in it.
    public static <T> Iterator<T> emptyIterator() {
        // Take an iterator from an empty list.
        return Collections.<T>emptyList().iterator();
    // End of the method emptyIterator.
    }

    // Give a list with no items that cannot be changed by adding.
    public static <T> List<T> emptyList() {
        // A "zero copies" list is empty.
        return new Copies<>(0, null);
    // End of the method emptyList.
    }

    // Give an empty set (a group with no repeats) that cannot be changed.
    public static <T> Set<T> emptySet() {
        // Wrap a new empty set in a read-only cover.
        return new UnmodifiableSet<>(new java.util.HashSet<>());
    // End of the method emptySet.
    }

    // Give an empty map (pairs of key and value) that cannot be changed.
    public static <K, V> Map<K, V> emptyMap() {
        // Wrap a new empty map in a read-only cover.
        return new UnmodifiableMap<>(new java.util.HashMap<>());
    // End of the method emptyMap.
    }

    // Give a read-only list with exactly one item.
    public static <T> List<T> singletonList(T value) {
        // A "one copy" list does the job.
        return new Copies<>(1, value);
    // End of the method singletonList.
    }

    // Give a read-only set with exactly one item.
    public static <T> Set<T> singleton(T value) {
        // Make an ordinary set.
        java.util.Set<T> set = new java.util.HashSet<>();
        // Put the one item in.
        set.add(value);
        // Wrap it so it cannot be changed.
        return new UnmodifiableSet<>(set);
    // End of the method singleton.
    }

    // Give a read-only map with exactly one pair.
    public static <K, V> Map<K, V> singletonMap(K key, V value) {
        // Make an ordinary map.
        Map<K, V> map = new java.util.HashMap<>();
        // Put the one pair in.
        map.put(key, value);
        // Wrap it so it cannot be changed.
        return new UnmodifiableMap<>(map);
    // End of the method singletonMap.
    }

    // Give a look-but-don't-touch view of a collection.
    public static <T> Collection<T> unmodifiableCollection(Collection<? extends T> collection) {
        // Wrap it in the read-only class.
        return new UnmodifiableCollection<>(collection);
    // End of the method unmodifiableCollection.
    }

    // Give a read-only view of a list.
    public static <T> List<T> unmodifiableList(List<? extends T> list) {
        // Does the list allow quick jumping to any position (RandomAccess)?
        return list instanceof RandomAccess
                // Yes: use the wrapper that keeps that promise.
                ? new UnmodifiableRandomAccessList<>(list)
                // No: use the plain read-only wrapper.
                : new UnmodifiableList<>(list);
    // End of the method unmodifiableList.
    }

    // Give a read-only view of a set.
    public static <T> Set<T> unmodifiableSet(Set<? extends T> set) {
        // Wrap it.
        return new UnmodifiableSet<>(set);
    // End of the method unmodifiableSet.
    }

    // Give a read-only view of a map.
    public static <K, V> Map<K, V> unmodifiableMap(Map<? extends K, ? extends V> map) {
        // Wrap it.
        return new UnmodifiableMap<>(map);
    // End of the method unmodifiableMap.
    }

    // Give a thread-safe view; a thread is one line of work, and many can run at once.
    public static <T> Collection<T> synchronizedCollection(Collection<T> collection) {
        // Wrap it so only one thread uses it at a time; null means the wrapper is its own lock.
        return new SynchronizedCollection<>(collection, null);
    // End of the method synchronizedCollection.
    }

    // Give a thread-safe view of a list.
    public static <T> List<T> synchronizedList(List<T> list) {
        // Can the list jump quickly to any position?
        return list instanceof RandomAccess
                // Yes: use the wrapper that says so.
                ? new SynchronizedRandomAccessList<>(list, null)
                // No: use the plain thread-safe list wrapper.
                : new SynchronizedList<>(list, null);
    // End of the method synchronizedList.
    }

    // Give a thread-safe view of a set.
    public static <T> Set<T> synchronizedSet(Set<T> set) {
        // Wrap it.
        return new SynchronizedSet<>(set, null);
    // End of the method synchronizedSet.
    }

    // Give a thread-safe view of a map.
    public static <K, V> Map<K, V> synchronizedMap(Map<K, V> map) {
        // Wrap it.
        return new SynchronizedMap<>(map);
    // End of the method synchronizedMap.
    }

    // Tell Java not to warn about the type change.
    @SuppressWarnings("unchecked")
    // A helper that makes the "natural order" rule.
    private static <T> Comparator<T> naturalOrdering() {
        // A short inline function: ask the first item to compare itself with the second.
        return (first, second) -> ((Comparable<Object>) first).compareTo(second);
    // End of the method naturalOrdering.
    }

    // A list that pretends to hold many copies of one value; "Serializable" means it can be saved as bytes.
    private static final class Copies<E> extends AbstractList<E> implements RandomAccess, Serializable {
        // A version number used when saving and loading the object.
        private static final long serialVersionUID = 1L;
        // How many copies the list has; "final" means it never changes.
        private final int count;
        // The single value that every position shows.
        private final E value;

        // The constructor builds a new Copies list.
        private Copies(int count, E value) {
            // Remember the count.
            this.count = count;
            // Remember the value.
            this.value = value;
        // End of the method Copies.
        }

        // Replace the inherited method.
        @Override
        // Tell how many items there are.
        public int size() {
            // That is the count.
            return count;
        // End of the method size.
        }

        // Replace the inherited method.
        @Override
        // Read the item at a position.
        public E get(int index) {
            // Cause an error if the position is out of range.
            Objects.checkIndex(index, count);
            // Every position holds the same value.
            return value;
        // End of the method get.
        }

        // Replace the inherited method.
        @Override
        // Removing matching items is not allowed.
        public boolean removeIf(Predicate<? super E> filter) {
            // So throw an error.
            throw new UnsupportedOperationException();
        // End of the method removeIf.
        }

        // Replace the inherited method.
        @Override
        // Changing every item is not allowed.
        public void replaceAll(UnaryOperator<E> operator) {
            // So throw an error.
            throw new UnsupportedOperationException();
        // End of the method replaceAll.
        }

        // Replace the inherited method.
        @Override
        // Sorting is not allowed.
        public void sort(Comparator<? super E> comparator) {
            // So throw an error.
            throw new UnsupportedOperationException();
        // End of the method sort.
        }
    // End of the class Copies.
    }

    // The read-only cover around a collection.
    private static class UnmodifiableCollection<E> implements Collection<E>, Serializable {
        // Version number for saving.
        private static final long serialVersionUID = 1L;
        // The real collection hidden inside.
        final Collection<? extends E> source;

        // Build the cover around a collection.
        UnmodifiableCollection(Collection<? extends E> source) {
            // Store it, and fail right away if it is null (missing).
            this.source = Objects.requireNonNull(source);
        // End of the method UnmodifiableCollection.
        }

        // Replace the promised method.
        @Override
        // How many items?
        public int size() {
            // Ask the real collection.
            return source.size();
        // End of the method size.
        }

        // Replace the promised method.
        @Override
        // Is it empty?
        public boolean isEmpty() {
            // Ask the real collection.
            return source.isEmpty();
        // End of the method isEmpty.
        }

        // Replace the promised method.
        @Override
        // Is the value inside?
        public boolean contains(Object value) {
            // Ask the real collection.
            return source.contains(value);
        // End of the method contains.
        }

        // Replace the promised method.
        @Override
        // Are all of these values inside?
        public boolean containsAll(Collection<?> other) {
            // Ask the real collection.
            return source.containsAll(other);
        // End of the method containsAll.
        }

        // Replace the promised method.
        @Override
        // Copy the items into an array.
        public Object[] toArray() {
            // Let the real collection do it.
            return source.toArray();
        // End of the method toArray.
        }

        // Replace the promised method.
        @Override
        // Copy the items into an array of a chosen type.
        public <T> T[] toArray(T[] destination) {
            // Let the real collection do it.
            return source.toArray(destination);
        // End of the method toArray.
        }

        // Replace the promised method.
        @Override
        // Give an iterator that can only read.
        public Iterator<E> iterator() {
            // Get the real iterator.
            Iterator<? extends E> iterator = source.iterator();
            // Wrap it in a new one that has no working remove.
            return new Iterator<E>() {
                // Replace the promised method.
                @Override
                // Is there another item?
                public boolean hasNext() {
                    // Ask the real iterator.
                    return iterator.hasNext();
                // End of the method hasNext.
                }

                // Replace the promised method.
                @Override
                // Give the next item.
                public E next() {
                    // Ask the real iterator.
                    return iterator.next();
                // End of the method next.
                }
            // End of this small class that was written in place.
            };
        // End of the method iterator.
        }

        // Replace the promised method.
        @Override
        // Adding is asked for.
        public boolean add(E value) {
            // Refuse with an error: this view is read-only.
            throw new UnsupportedOperationException();
        // End of the method add.
        }

        // Replace the promised method.
        @Override
        // Removing is asked for.
        public boolean remove(Object value) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method remove.
        }

        // Replace the promised method.
        @Override
        // Adding many is asked for.
        public boolean addAll(Collection<? extends E> other) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method addAll.
        }

        // Replace the promised method.
        @Override
        // Removing many is asked for.
        public boolean removeAll(Collection<?> other) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method removeAll.
        }

        // Replace the promised method.
        @Override
        // Keeping only some items is asked for.
        public boolean retainAll(Collection<?> other) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method retainAll.
        }

        // Replace the inherited method.
        @Override
        // Removing items that match a test is asked for.
        public boolean removeIf(Predicate<? super E> filter) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method removeIf.
        }

        // Replace the promised method.
        @Override
        // Emptying is asked for.
        public void clear() {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method clear.
        }

        // Replace the inherited method.
        @Override
        // Turn the collection into text.
        public String toString() {
            // Use the real collection's text.
            return source.toString();
        // End of the method toString.
        }
    // End of the class UnmodifiableCollection.
    }

    // The read-only cover for a set.
    private static class UnmodifiableSet<E> extends UnmodifiableCollection<E> implements Set<E> {
        // Version number for saving.
        private static final long serialVersionUID = 1L;

        // Build the cover around a set.
        UnmodifiableSet(Set<? extends E> source) {
            // Let the parent class store it.
            super(source);
        // End of the method UnmodifiableSet.
        }

        // Replace the inherited method.
        @Override
        // Is this set equal to another object?
        public boolean equals(Object object) {
            // True if it is the very same object, or the real set says they are equal.
            return object == this || source.equals(object);
        // End of the method equals.
        }

        // Replace the inherited method.
        @Override
        // A hash code is a number summing up the contents, used for quick finding.
        public int hashCode() {
            // Use the real set's number.
            return source.hashCode();
        // End of the method hashCode.
        }
    // End of the class UnmodifiableSet.
    }

    // The read-only cover for a list.
    private static class UnmodifiableList<E> extends UnmodifiableCollection<E> implements List<E> {
        // Version number for saving.
        private static final long serialVersionUID = 1L;
        // The real list hidden inside.
        private final List<? extends E> list;

        // Build the cover around a list.
        UnmodifiableList(List<? extends E> list) {
            // Give the list to the parent class.
            super(list);
            // Also keep it here as a list.
            this.list = list;
        // End of the method UnmodifiableList.
        }

        // Replace the promised method.
        @Override
        // Read the item at a position.
        public E get(int index) {
            // Ask the real list.
            return list.get(index);
        // End of the method get.
        }

        // Replace the promised method.
        @Override
        // Where does the value first appear?
        public int indexOf(Object value) {
            // Ask the real list.
            return list.indexOf(value);
        // End of the method indexOf.
        }

        // Replace the promised method.
        @Override
        // Where does the value last appear?
        public int lastIndexOf(Object value) {
            // Ask the real list.
            return list.lastIndexOf(value);
        // End of the method lastIndexOf.
        }

        // Replace the promised method.
        @Override
        // Give part of the list.
        public List<E> subList(int fromIndex, int toIndex) {
            // The part is also wrapped as read-only.
            return unmodifiableList(list.subList(fromIndex, toIndex));
        // End of the method subList.
        }

        // Replace the promised method.
        @Override
        // Give a walker that starts at the beginning.
        public ListIterator<E> listIterator() {
            // Start at position 0.
            return listIterator(0);
        // End of the method listIterator.
        }

        // Replace the promised method.
        @Override
        // Give a walker that starts at a chosen position.
        public ListIterator<E> listIterator(int index) {
            // Get the real walker.
            ListIterator<? extends E> iterator = list.listIterator(index);
            // Wrap it in a read-only walker.
            return new ListIterator<E>() {
                // Replace the promised method.
                @Override
                // Is there an item ahead?
                public boolean hasNext() {
                    // Ask the real walker.
                    return iterator.hasNext();
                // End of the method hasNext.
                }

                // Replace the promised method.
                @Override
                // Step forward and give that item.
                public E next() {
                    // Ask the real walker.
                    return iterator.next();
                // End of the method next.
                }

                // Replace the promised method.
                @Override
                // Is there an item behind?
                public boolean hasPrevious() {
                    // Ask the real walker.
                    return iterator.hasPrevious();
                // End of the method hasPrevious.
                }

                // Replace the promised method.
                @Override
                // Step back and give that item.
                public E previous() {
                    // Ask the real walker.
                    return iterator.previous();
                // End of the method previous.
                }

                // Replace the promised method.
                @Override
                // Position of the item ahead.
                public int nextIndex() {
                    // Ask the real walker.
                    return iterator.nextIndex();
                // End of the method nextIndex.
                }

                // Replace the promised method.
                @Override
                // Position of the item behind.
                public int previousIndex() {
                    // Ask the real walker.
                    return iterator.previousIndex();
                // End of the method previousIndex.
                }

                // Replace the promised method.
                @Override
                // Removing through the walker is asked for.
                public void remove() {
                    // Refuse with an error.
                    throw new UnsupportedOperationException();
                // End of the method remove.
                }

                // Replace the promised method.
                @Override
                // Changing through the walker is asked for.
                public void set(E value) {
                    // Refuse with an error.
                    throw new UnsupportedOperationException();
                // End of the method set.
                }

                // Replace the promised method.
                @Override
                // Adding through the walker is asked for.
                public void add(E value) {
                    // Refuse with an error.
                    throw new UnsupportedOperationException();
                // End of the method add.
                }
            // End of this small class that was written in place.
            };
        // End of the method listIterator.
        }

        // Replace the promised method.
        @Override
        // Changing an item is asked for.
        public E set(int index, E value) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method set.
        }

        // Replace the promised method.
        @Override
        // Inserting at a position is asked for.
        public void add(int index, E value) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method add.
        }

        // Replace the promised method.
        @Override
        // Removing at a position is asked for.
        public E remove(int index) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method remove.
        }

        // Replace the promised method.
        @Override
        // Inserting many is asked for.
        public boolean addAll(int index, Collection<? extends E> other) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method addAll.
        }

        // Replace the inherited method.
        @Override
        // Changing every item is asked for.
        public void replaceAll(UnaryOperator<E> operator) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method replaceAll.
        }

        // Replace the inherited method.
        @Override
        // Sorting is asked for.
        public void sort(Comparator<? super E> comparator) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method sort.
        }

        // Replace the inherited method.
        @Override
        // Is this list equal to another object?
        public boolean equals(Object object) {
            // True if the same object, or the real list says equal.
            return object == this || list.equals(object);
        // End of the method equals.
        }

        // Replace the inherited method.
        @Override
        // A number summing up the contents.
        public int hashCode() {
            // Use the real list's number.
            return list.hashCode();
        // End of the method hashCode.
        }
    // End of the class UnmodifiableList.
    }

    // Read-only list that also promises quick jumping to any position.
    private static final class UnmodifiableRandomAccessList<E> extends UnmodifiableList<E> implements RandomAccess {
        // Version number for saving.
        private static final long serialVersionUID = 1L;

        // Build it around a list.
        UnmodifiableRandomAccessList(List<? extends E> list) {
            // Let the parent class do the work.
            super(list);
        // End of the method UnmodifiableRandomAccessList.
        }
    // End of the class UnmodifiableRandomAccessList.
    }

    // The read-only cover for a map (key and value pairs).
    private static final class UnmodifiableMap<K, V> extends AbstractMap<K, V> implements Serializable {
        // Version number for saving.
        private static final long serialVersionUID = 1L;
        // The real map hidden inside.
        private final Map<? extends K, ? extends V> source;

        // Build the cover around a map.
        UnmodifiableMap(Map<? extends K, ? extends V> source) {
            // Store it, and fail if it is null.
            this.source = Objects.requireNonNull(source);
        // End of the method UnmodifiableMap.
        }

        // Replace the inherited method.
        @Override
        // How many pairs?
        public int size() {
            // Ask the real map.
            return source.size();
        // End of the method size.
        }

        // Replace the inherited method.
        @Override
        // Find the value stored for a key.
        public V get(Object key) {
            // Ask the real map.
            return source.get(key);
        // End of the method get.
        }

        // Replace the inherited method.
        @Override
        // Is this key present?
        public boolean containsKey(Object key) {
            // Ask the real map.
            return source.containsKey(key);
        // End of the method containsKey.
        }

        // Replace the inherited method.
        @Override
        // Is this value present?
        public boolean containsValue(Object value) {
            // Ask the real map.
            return source.containsValue(value);
        // End of the method containsValue.
        }

        // Replace the inherited method.
        @Override
        // Give the set of all key-value pairs.
        public Set<Map.Entry<K, V>> entrySet() {
            // Build a read-only set of pairs right here.
            return new AbstractSet<Map.Entry<K, V>>() {
                // Replace the promised method.
                @Override
                // How many pairs?
                public int size() {
                    // Ask the real map.
                    return source.size();
                // End of the method size.
                }

                // Replace the promised method.
                @Override
                // Give a walker over the pairs.
                public Iterator<Map.Entry<K, V>> iterator() {
                    // Get the real walker.
                    Iterator<? extends Map.Entry<? extends K, ? extends V>> iterator = source.entrySet().iterator();
                    // Wrap it in a safe walker.
                    return new Iterator<Map.Entry<K, V>>() {
                        // Replace the promised method.
                        @Override
                        // Is there another pair?
                        public boolean hasNext() {
                            // Ask the real walker.
                            return iterator.hasNext();
                        // End of the method hasNext.
                        }

                        // Replace the promised method.
                        @Override
                        // Give the next pair.
                        public Map.Entry<K, V> next() {
                            // Take the real pair.
                            Map.Entry<? extends K, ? extends V> entry = iterator.next();
                            // Give back a copy that cannot be changed.
                            return new AbstractMap.SimpleImmutableEntry<>(entry.getKey(), entry.getValue());
                        // End of the method next.
                        }

                        // Replace the inherited method.
                        @Override
                        // Removing through the walker is asked for.
                        public void remove() {
                            // Refuse with an error.
                            throw new UnsupportedOperationException();
                        // End of the method remove.
                        }
                    // End of this small class that was written in place.
                    };
                // End of the method iterator.
                }

                // Replace the inherited method.
                @Override
                // Removing matching pairs is asked for.
                public boolean removeIf(Predicate<? super Map.Entry<K, V>> filter) {
                    // Refuse with an error.
                    throw new UnsupportedOperationException();
                // End of the method removeIf.
                }

                // Replace the inherited method.
                @Override
                // Removing one pair is asked for.
                public boolean remove(Object value) {
                    // Refuse with an error.
                    throw new UnsupportedOperationException();
                // End of the method remove.
                }

                // Replace the inherited method.
                @Override
                // Removing many pairs is asked for.
                public boolean removeAll(Collection<?> other) {
                    // Refuse with an error.
                    throw new UnsupportedOperationException();
                // End of the method removeAll.
                }

                // Replace the inherited method.
                @Override
                // Keeping only some pairs is asked for.
                public boolean retainAll(Collection<?> other) {
                    // Refuse with an error.
                    throw new UnsupportedOperationException();
                // End of the method retainAll.
                }

                // Replace the inherited method.
                @Override
                // Emptying is asked for.
                public void clear() {
                    // Refuse with an error.
                    throw new UnsupportedOperationException();
                // End of the method clear.
                }
            // End of this small class that was written in place.
            };
        // End of the method entrySet.
        }

        // Replace the inherited method.
        @Override
        // Give all the keys.
        public Set<K> keySet() {
            // Wrapped as read-only.
            return unmodifiableSet(source.keySet());
        // End of the method keySet.
        }

        // Replace the inherited method.
        @Override
        // Give all the values.
        public Collection<V> values() {
            // Wrapped as read-only.
            return unmodifiableCollection(source.values());
        // End of the method values.
        }

        // Replace the inherited method.
        @Override
        // Storing a pair is asked for.
        public V put(K key, V value) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method put.
        }

        // Replace the inherited method.
        @Override
        // Removing a key is asked for.
        public V remove(Object key) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method remove.
        }

        // Replace the inherited method.
        @Override
        // Storing many pairs is asked for.
        public void putAll(Map<? extends K, ? extends V> other) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method putAll.
        }

        // Replace the inherited method.
        @Override
        // Emptying the map is asked for.
        public void clear() {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method clear.
        }

        // Replace the inherited method.
        @Override
        // Changing every value is asked for.
        public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method replaceAll.
        }

        // Replace the inherited method.
        @Override
        // Store-if-missing is asked for.
        public V putIfAbsent(K key, V value) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method putIfAbsent.
        }

        // Replace the inherited method.
        @Override
        // Remove only if the pair matches is asked for.
        public boolean remove(Object key, Object value) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method remove.
        }

        // Replace the inherited method.
        @Override
        // Replace only if the old value matches is asked for.
        public boolean replace(K key, V oldValue, V newValue) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method replace.
        }

        // Replace the inherited method.
        @Override
        // Replacing a key's value is asked for.
        public V replace(K key, V value) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method replace.
        }

        // Replace the inherited method.
        @Override
        // Calculate-and-store if the key is missing is asked for.
        public V computeIfAbsent(K key, Function<? super K, ? extends V> function) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method computeIfAbsent.
        }

        // Replace the inherited method.
        @Override
        // Recalculate if the key is present is asked for.
        public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> function) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method computeIfPresent.
        }

        // Replace the inherited method.
        @Override
        // Recalculating a value is asked for.
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> function) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method compute.
        }

        // Replace the inherited method.
        @Override
        // Combining values is asked for.
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> function) {
            // Refuse with an error.
            throw new UnsupportedOperationException();
        // End of the method merge.
        }
    // End of the class UnmodifiableMap.
    }

    // A thread-safe cover around a collection: a lock lets only one thread in at a time.
    private static class SynchronizedCollection<E> implements Collection<E>, Serializable {
        // Version number for saving.
        private static final long serialVersionUID = 1L;
        // The real collection inside.
        final Collection<E> source;
        // The object used as the lock (mutex means "only one at a time").
        final Object mutex;

        // Build the cover with a collection and a lock.
        SynchronizedCollection(Collection<E> source, Object mutex) {
            // Store the collection, failing if it is null.
            this.source = Objects.requireNonNull(source);
            // Use the given lock, or this wrapper itself if none.
            this.mutex = mutex == null ? this : mutex;
        // End of the method SynchronizedCollection.
        }

        // Replace the promised method.
        @Override
        // How many items?
        public int size() {
            // Lock, so other threads wait.
            synchronized (mutex) {
                // Ask the real collection.
                return source.size();
            // End of the part only one thread can run at a time.
            }
        // End of the method size.
        }

        // Replace the promised method.
        @Override
        // Is it empty?
        public boolean isEmpty() {
            // Lock.
            synchronized (mutex) {
                // Ask the real collection.
                return source.isEmpty();
            // End of the part only one thread can run at a time.
            }
        // End of the method isEmpty.
        }

        // Replace the promised method.
        @Override
        // Is the value inside?
        public boolean contains(Object value) {
            // Lock.
            synchronized (mutex) {
                // Ask the real collection.
                return source.contains(value);
            // End of the part only one thread can run at a time.
            }
        // End of the method contains.
        }

        // Replace the promised method.
        @Override
        // Are all these values inside?
        public boolean containsAll(Collection<?> other) {
            // Lock.
            synchronized (mutex) {
                // Ask the real collection.
                return source.containsAll(other);
            // End of the part only one thread can run at a time.
            }
        // End of the method containsAll.
        }

        // Replace the promised method.
        @Override
        // Copy into an array.
        public Object[] toArray() {
            // Lock.
            synchronized (mutex) {
                // Let the real collection copy.
                return source.toArray();
            // End of the part only one thread can run at a time.
            }
        // End of the method toArray.
        }

        // Replace the promised method.
        @Override
        // Copy into an array of a chosen type.
        public <T> T[] toArray(T[] destination) {
            // Lock.
            synchronized (mutex) {
                // Let the real collection copy.
                return source.toArray(destination);
            // End of the part only one thread can run at a time.
            }
        // End of the method toArray.
        }

        // Replace the promised method.
        @Override
        // Add one item.
        public boolean add(E value) {
            // Lock.
            synchronized (mutex) {
                // Add it to the real collection.
                return source.add(value);
            // End of the part only one thread can run at a time.
            }
        // End of the method add.
        }

        // Replace the promised method.
        @Override
        // Remove one item.
        public boolean remove(Object value) {
            // Lock.
            synchronized (mutex) {
                // Remove it from the real collection.
                return source.remove(value);
            // End of the part only one thread can run at a time.
            }
        // End of the method remove.
        }

        // Replace the promised method.
        @Override
        // Add many items.
        public boolean addAll(Collection<? extends E> other) {
            // Lock.
            synchronized (mutex) {
                // Add them to the real collection.
                return source.addAll(other);
            // End of the part only one thread can run at a time.
            }
        // End of the method addAll.
        }

        // Replace the promised method.
        @Override
        // Remove many items.
        public boolean removeAll(Collection<?> other) {
            // Lock.
            synchronized (mutex) {
                // Remove them from the real collection.
                return source.removeAll(other);
            // End of the part only one thread can run at a time.
            }
        // End of the method removeAll.
        }

        // Replace the promised method.
        @Override
        // Keep only the given items.
        public boolean retainAll(Collection<?> other) {
            // Lock.
            synchronized (mutex) {
                // Let the real collection do it.
                return source.retainAll(other);
            // End of the part only one thread can run at a time.
            }
        // End of the method retainAll.
        }

        // Replace the inherited method.
        @Override
        // Remove every item that passes a test.
        public boolean removeIf(Predicate<? super E> filter) {
            // Lock.
            synchronized (mutex) {
                // Let the real collection do it.
                return source.removeIf(filter);
            // End of the part only one thread can run at a time.
            }
        // End of the method removeIf.
        }

        // Replace the inherited method.
        @Override
        // Do an action on every item.
        public void forEach(Consumer<? super E> action) {
            // Lock.
            synchronized (mutex) {
                // Let the real collection run it.
                source.forEach(action);
            // End of the part only one thread can run at a time.
            }
        // End of the method forEach.
        }

        // Replace the promised method.
        @Override
        // Empty the collection.
        public void clear() {
            // Lock.
            synchronized (mutex) {
                // Clear the real one.
                source.clear();
            // End of the part only one thread can run at a time.
            }
        // End of the method clear.
        }

        // Replace the promised method.
        @Override
        // Give a walker.
        public Iterator<E> iterator() {
            // Note: no lock here, so the caller must lock the wrapper while walking.
            return source.iterator();
        // End of the method iterator.
        }

        // Replace the inherited method.
        @Override
        // Give a splittable walker (used for sharing work).
        public Spliterator<E> spliterator() {
            // No lock here either; the caller must lock.
            return source.spliterator();
        // End of the method spliterator.
        }

        // Replace the inherited method.
        @Override
        // Give a stream (a pipeline of items).
        public Stream<E> stream() {
            // No lock here; the caller must lock.
            return source.stream();
        // End of the method stream.
        }

        // Replace the inherited method.
        @Override
        // Turn into text.
        public String toString() {
            // Lock.
            synchronized (mutex) {
                // Use the real collection's text.
                return source.toString();
            // End of the part only one thread can run at a time.
            }
        // End of the method toString.
        }
    // End of the class SynchronizedCollection.
    }

    // A thread-safe cover for a set.
    private static final class SynchronizedSet<E> extends SynchronizedCollection<E> implements Set<E> {
        // Version number for saving.
        private static final long serialVersionUID = 1L;

        // Build it with a set and a lock.
        SynchronizedSet(Set<E> source, Object mutex) {
            // Let the parent class store them.
            super(source, mutex);
        // End of the method SynchronizedSet.
        }

        // Replace the inherited method.
        @Override
        // Is this set equal to another object?
        public boolean equals(Object object) {
            // Is it the very same object?
            if (this == object) {
                // Then yes, no lock needed.
                return true;
            // End of the if block.
            }
            // Lock.
            synchronized (mutex) {
                // Ask the real set.
                return source.equals(object);
            // End of the part only one thread can run at a time.
            }
        // End of the method equals.
        }

        // Replace the inherited method.
        @Override
        // A number summing up the contents.
        public int hashCode() {
            // Lock.
            synchronized (mutex) {
                // Ask the real set.
                return source.hashCode();
            // End of the part only one thread can run at a time.
            }
        // End of the method hashCode.
        }
    // End of the class SynchronizedSet.
    }

    // A thread-safe cover for a list.
    private static class SynchronizedList<E> extends SynchronizedCollection<E> implements List<E> {
        // Version number for saving.
        private static final long serialVersionUID = 1L;
        // The real list inside.
        private final List<E> list;

        // Build it with a list and a lock.
        SynchronizedList(List<E> list, Object mutex) {
            // Let the parent class store them.
            super(list, mutex);
            // Also keep it here as a list.
            this.list = list;
        // End of the method SynchronizedList.
        }

        // Replace the promised method.
        @Override
        // Read a position.
        public E get(int index) {
            // Lock.
            synchronized (mutex) {
                // Ask the real list.
                return list.get(index);
            // End of the part only one thread can run at a time.
            }
        // End of the method get.
        }

        // Replace the promised method.
        @Override
        // Change the item at a position.
        public E set(int index, E value) {
            // Lock.
            synchronized (mutex) {
                // Change it in the real list.
                return list.set(index, value);
            // End of the part only one thread can run at a time.
            }
        // End of the method set.
        }

        // Replace the promised method.
        @Override
        // Insert at a position.
        public void add(int index, E value) {
            // Lock.
            synchronized (mutex) {
                // Insert into the real list.
                list.add(index, value);
            // End of the part only one thread can run at a time.
            }
        // End of the method add.
        }

        // Replace the promised method.
        @Override
        // Remove at a position.
        public E remove(int index) {
            // Lock.
            synchronized (mutex) {
                // Remove from the real list.
                return list.remove(index);
            // End of the part only one thread can run at a time.
            }
        // End of the method remove.
        }

        // Replace the promised method.
        @Override
        // Insert many at a position.
        public boolean addAll(int index, Collection<? extends E> other) {
            // Lock.
            synchronized (mutex) {
                // Insert them into the real list.
                return list.addAll(index, other);
            // End of the part only one thread can run at a time.
            }
        // End of the method addAll.
        }

        // Replace the promised method.
        @Override
        // First position of a value.
        public int indexOf(Object value) {
            // Lock.
            synchronized (mutex) {
                // Ask the real list.
                return list.indexOf(value);
            // End of the part only one thread can run at a time.
            }
        // End of the method indexOf.
        }

        // Replace the promised method.
        @Override
        // Last position of a value.
        public int lastIndexOf(Object value) {
            // Lock.
            synchronized (mutex) {
                // Ask the real list.
                return list.lastIndexOf(value);
            // End of the part only one thread can run at a time.
            }
        // End of the method lastIndexOf.
        }

        // Replace the inherited method.
        @Override
        // Change every item with a function.
        public void replaceAll(UnaryOperator<E> operator) {
            // Lock.
            synchronized (mutex) {
                // Let the real list do it.
                list.replaceAll(operator);
            // End of the part only one thread can run at a time.
            }
        // End of the method replaceAll.
        }

        // Replace the inherited method.
        @Override
        // Sort the list.
        public void sort(Comparator<? super E> comparator) {
            // Lock.
            synchronized (mutex) {
                // Sort the real list.
                list.sort(comparator);
            // End of the part only one thread can run at a time.
            }
        // End of the method sort.
        }

        // Replace the promised method.
        @Override
        // Give a two-way walker.
        public ListIterator<E> listIterator() {
            // No lock: the caller must lock while walking.
            return list.listIterator();
        // End of the method listIterator.
        }

        // Replace the promised method.
        @Override
        // Give a walker starting at a position.
        public ListIterator<E> listIterator(int index) {
            // No lock: the caller must lock while walking.
            return list.listIterator(index);
        // End of the method listIterator.
        }

        // Replace the promised method.
        @Override
        // Give part of the list.
        public List<E> subList(int fromIndex, int toIndex) {
            // Lock.
            synchronized (mutex) {
                // Wrap the part with the same lock, so both stay safe together.
                return new SynchronizedList<>(list.subList(fromIndex, toIndex), mutex);
            // End of the part only one thread can run at a time.
            }
        // End of the method subList.
        }

        // Replace the inherited method.
        @Override
        // Is this list equal to another object?
        public boolean equals(Object object) {
            // Same object?
            if (this == object) {
                // Then yes.
                return true;
            // End of the if block.
            }
            // Lock.
            synchronized (mutex) {
                // Ask the real list.
                return list.equals(object);
            // End of the part only one thread can run at a time.
            }
        // End of the method equals.
        }

        // Replace the inherited method.
        @Override
        // A number summing up the contents.
        public int hashCode() {
            // Lock.
            synchronized (mutex) {
                // Ask the real list.
                return list.hashCode();
            // End of the part only one thread can run at a time.
            }
        // End of the method hashCode.
        }
    // End of the class SynchronizedList.
    }

    // Thread-safe list that also promises quick jumping to any position.
    private static final class SynchronizedRandomAccessList<E> extends SynchronizedList<E> implements RandomAccess {
        // Version number for saving.
        private static final long serialVersionUID = 1L;

        // Build it with a list and a lock.
        SynchronizedRandomAccessList(List<E> list, Object mutex) {
            // Let the parent class do the work.
            super(list, mutex);
        // End of the method SynchronizedRandomAccessList.
        }
    // End of the class SynchronizedRandomAccessList.
    }

    // A thread-safe cover for a map.
    private static final class SynchronizedMap<K, V> implements Map<K, V>, Serializable {
        // Version number for saving.
        private static final long serialVersionUID = 1L;
        // The real map inside.
        private final Map<K, V> source;

        // Build the cover around a map.
        SynchronizedMap(Map<K, V> source) {
            // Store it, failing if it is null.
            this.source = Objects.requireNonNull(source);
        // End of the method SynchronizedMap.
        }

        // Replace the promised method.
        @Override
        // How many pairs? "synchronized" lets only one thread in at a time.
        public synchronized int size() {
            // Ask the real map.
            return source.size();
        // End of the method size.
        }

        // Replace the promised method.
        @Override
        // Is it empty? (locked)
        public synchronized boolean isEmpty() {
            // Ask the real map.
            return source.isEmpty();
        // End of the method isEmpty.
        }

        // Replace the promised method.
        @Override
        // Is the key present? (locked)
        public synchronized boolean containsKey(Object key) {
            // Ask the real map.
            return source.containsKey(key);
        // End of the method containsKey.
        }

        // Replace the promised method.
        @Override
        // Is the value present? (locked)
        public synchronized boolean containsValue(Object value) {
            // Ask the real map.
            return source.containsValue(value);
        // End of the method containsValue.
        }

        // Replace the promised method.
        @Override
        // Find a key's value (locked).
        public synchronized V get(Object key) {
            // Ask the real map.
            return source.get(key);
        // End of the method get.
        }

        // Replace the promised method.
        @Override
        // Store a pair (locked).
        public synchronized V put(K key, V value) {
            // Pass it to the real map and return the old value.
            return source.put(key, value);
        // End of the method put.
        }

        // Replace the promised method.
        @Override
        // Remove a key (locked).
        public synchronized V remove(Object key) {
            // Pass it to the real map.
            return source.remove(key);
        // End of the method remove.
        }

        // Replace the promised method.
        @Override
        // Store many pairs (locked).
        public synchronized void putAll(Map<? extends K, ? extends V> other) {
            // Pass them to the real map.
            source.putAll(other);
        // End of the method putAll.
        }

        // Replace the promised method.
        @Override
        // Empty the map (locked).
        public synchronized void clear() {
            // Clear the real map.
            source.clear();
        // End of the method clear.
        }

        // Replace the promised method.
        @Override
        // Give the keys (locked).
        public synchronized Set<K> keySet() {
            // Wrap them using the same lock as the map.
            return new SynchronizedSet<>(source.keySet(), this);
        // End of the method keySet.
        }

        // Replace the promised method.
        @Override
        // Give the values (locked).
        public synchronized Collection<V> values() {
            // Wrap them using the same lock.
            return new SynchronizedCollection<>(source.values(), this);
        // End of the method values.
        }

        // Replace the promised method.
        @Override
        // Give the pairs (locked).
        public synchronized Set<Map.Entry<K, V>> entrySet() {
            // Wrap them using the same lock.
            return new SynchronizedSet<>(source.entrySet(), this);
        // End of the method entrySet.
        }

        // Replace the inherited method.
        @Override
        // Get a value, or a backup answer if the key is missing (locked).
        public synchronized V getOrDefault(Object key, V defaultValue) {
            // Ask the real map.
            return source.getOrDefault(key, defaultValue);
        // End of the method getOrDefault.
        }

        // Replace the inherited method.
        @Override
        // Do an action on every pair (locked).
        public synchronized void forEach(BiConsumer<? super K, ? super V> action) {
            // Let the real map run it.
            source.forEach(action);
        // End of the method forEach.
        }

        // Replace the inherited method.
        @Override
        // Recalculate every value (locked).
        public synchronized void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
            // Let the real map do it.
            source.replaceAll(function);
        // End of the method replaceAll.
        }

        // Replace the inherited method.
        @Override
        // Store only if the key is missing (locked).
        public synchronized V putIfAbsent(K key, V value) {
            // Pass it to the real map.
            return source.putIfAbsent(key, value);
        // End of the method putIfAbsent.
        }

        // Replace the inherited method.
        @Override
        // Remove only if key and value match (locked).
        public synchronized boolean remove(Object key, Object value) {
            // Pass it to the real map.
            return source.remove(key, value);
        // End of the method remove.
        }

        // Replace the inherited method.
        @Override
        // Replace only if the old value matches (locked).
        public synchronized boolean replace(K key, V oldValue, V newValue) {
            // Pass it to the real map.
            return source.replace(key, oldValue, newValue);
        // End of the method replace.
        }

        // Replace the inherited method.
        @Override
        // Replace a key's value only if the key exists (locked).
        public synchronized V replace(K key, V value) {
            // Pass it to the real map.
            return source.replace(key, value);
        // End of the method replace.
        }

        // Replace the inherited method.
        @Override
        // If the key is missing, calculate and store a value (locked).
        public synchronized V computeIfAbsent(K key, Function<? super K, ? extends V> function) {
            // Pass it to the real map.
            return source.computeIfAbsent(key, function);
        // End of the method computeIfAbsent.
        }

        // Replace the inherited method.
        @Override
        // If the key is present, recalculate its value (locked).
        public synchronized V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> function) {
            // Pass it to the real map.
            return source.computeIfPresent(key, function);
        // End of the method computeIfPresent.
        }

        // Replace the inherited method.
        @Override
        // Calculate a new value for a key (locked).
        public synchronized V compute(K key, BiFunction<? super K, ? super V, ? extends V> function) {
            // Pass it to the real map.
            return source.compute(key, function);
        // End of the method compute.
        }

        // Replace the inherited method.
        @Override
        // Combine a new value with any old one (locked).
        public synchronized V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> function) {
            // Pass it to the real map.
            return source.merge(key, value, function);
        // End of the method merge.
        }

        // Replace the inherited method.
        @Override
        // Is this map equal to another object? (locked)
        public synchronized boolean equals(Object object) {
            // True if same object or the real map says equal.
            return this == object || source.equals(object);
        // End of the method equals.
        }

        // Replace the inherited method.
        @Override
        // A number summing up the contents (locked).
        public synchronized int hashCode() {
            // Ask the real map.
            return source.hashCode();
        // End of the method hashCode.
        }

        // Replace the inherited method.
        @Override
        // Turn into text (locked).
        public synchronized String toString() {
            // Use the real map's text.
            return source.toString();
        // End of the method toString.
        }
    // End of the class SynchronizedMap.
    }
// End of the class Collections.
}
