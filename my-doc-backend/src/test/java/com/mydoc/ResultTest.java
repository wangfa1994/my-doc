package com.mydoc;

import com.mydoc.common.result.Result;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResultTest {

    @Test
    void failureRejectsSuccessCode() {
        assertThatThrownBy(() -> Result.failure(0, "invalid"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
