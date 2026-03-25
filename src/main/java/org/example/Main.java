package org.example;

import java.util.ArrayList;

class ProofOfErasure {
    public static void main(String[] args) {
        ArrayList<String> a = new ArrayList<String>();
        ArrayList<Integer> b = new ArrayList<Integer>();
        System.out.println(a.equals(b));
    }
}
