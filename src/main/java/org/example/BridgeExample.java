package org.example;

public class BridgeExample {
    static class Container<T> {
        T value;
        public void set(T value) { this.value = value; }
        public T get() { return value; }
    }

    static class StringContainer extends Container<String> {
        @Override
        public void set(String value) {
            System.out.println("Setting string: " + value);
            super.set(value);
        }

        @Override
        public String get() {
            return super.get();
        }
    }

    public static void main(String[] args) {
        StringContainer sc = new StringContainer();
        sc.set("Hello");

        // This polymorphic call is why bridge methods exist
        Container<String> c = sc;
        c.set("World");  // Without bridge, this would call Container.set(Object)!
    }
}