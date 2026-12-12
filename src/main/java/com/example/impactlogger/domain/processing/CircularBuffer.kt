package com.example.impactlogger.domain.processing

class CircularBuffer(private val capacity: Int) {

    private val data = FloatArray(capacity)
    private var index = 0
    var size = 0
        private set

    init {
        require(capacity > 0) { "capacity must be > 0" }
    }

    fun add(value: Float) {
        data[index] = value
        index = (index + 1) % capacity
        if (size < capacity) size++
    }

    fun isFull(): Boolean = size == capacity

    fun toArray(): FloatArray =
        FloatArray(size) { i -> data[(index - size + i + capacity) % capacity] }

    fun clear() {
        index = 0
        size = 0
    }
}
