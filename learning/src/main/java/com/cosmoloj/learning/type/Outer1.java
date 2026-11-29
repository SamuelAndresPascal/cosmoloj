package com.cosmoloj.learning.type;

/**
 *
 * @author Samuel Andrés
 */
class Outer1 {

    private int i;

    class Sub extends Outer1 {

        Sub() {
            i = 42; // javac error: java: cannot reference i before supertype constructor has been called super();
        }
    }
}
