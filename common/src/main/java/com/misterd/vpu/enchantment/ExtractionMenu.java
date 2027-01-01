package com.misterd.vpu.enchantment;

import org.jspecify.annotations.Nullable;

public interface ExtractionMenu {
    int NEXT_BUTTON_ID = 0;

    @Nullable
    Extraction vpu$getExtraction();
}