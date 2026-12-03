package com.example.microrecipient;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NotificationBufferTest {
    @Test
    void takeOneReturnsAndRemovesOnlyTheOldestMessage() {
        NotificationBuffer buffer = new NotificationBuffer();
        buffer.add("first");
        buffer.add("second");

        assertThat(buffer.takeOne()).isEqualTo("first");
        assertThat(buffer.takeOne()).isEqualTo("second");
        assertThat(buffer.takeOne()).isNull();
    }
}
