package com.example.impactlogger.monitor

class CircularBuffer(private val capacity: Int) {

    private val data = FloatArray(capacity)
    private var index = 0
    private var size = 0

    fun add(value: Float) {
        data[index] = value
        index = (index + 1) % capacity
        if (size < capacity) size++
    }

    fun isFull(): Boolean = size == capacity

    fun toArray(): FloatArray {
        return FloatArray(size) { i -> data[(index - size + i + capacity) % capacity] }
    }
}