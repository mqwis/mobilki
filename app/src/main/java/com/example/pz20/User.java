package com.example.pz20;

public class User {

    private String name;
    private String state;
    private int age;
    private int StateSignal;

    public User(String name, String state, int age, int StateSignal) {
        this.name = name;
        this.state = state;
        this.age = age;
        this.StateSignal = StateSignal;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getStateSignal() {
        return StateSignal;
    }

    public void setStateSignal(int StateSignal) {
        this.StateSignal = StateSignal;
    }
}
