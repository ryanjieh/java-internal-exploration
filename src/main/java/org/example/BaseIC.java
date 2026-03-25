package org.example;

interface Base<T> {
    void set(T t);
}

interface I extends Base<String> {
    void set(String s);
}

class C implements I {
    public void set(String s) {}
}

