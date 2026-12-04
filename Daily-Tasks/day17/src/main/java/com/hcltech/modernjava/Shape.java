package com.hcltech.modernjava;

public sealed interface Shape permits Circle, Rectangle, Triangle {
    String label();
}