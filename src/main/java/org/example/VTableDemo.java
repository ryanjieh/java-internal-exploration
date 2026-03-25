package org.example;

public class VTableDemo {
    interface Flyable {
        void fly();
        void land();
    }

    interface Swimmable {
        void swim();
    }

    static class Animal {
        public void breathe() {
            System.out.println("Animal breathe");
        }
        public void eat() {
            System.out.println("eating");
        }
    }

    static class Duck extends Animal implements Flyable, Swimmable {
        @Override
        public void fly() {
            System.out.println("flying");
        }
        @Override
        public void land() {
            System.out.println("land");
        }
        @Override
        public void swim() { }
        public void quack() { }
        @Override
        public void breathe() {
            System.out.println("duck breathe");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Duck duck = new Duck();
        duck.land();
        duck.eat();
        duck.breathe();
        Flyable UFO = new Duck();
        UFO.fly();
        Animal unknownAnimal = new Duck();
        unknownAnimal.breathe();
    }
}