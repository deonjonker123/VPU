package com.misterd.vpu.enchantment;

import org.jetbrains.annotations.Nullable;

public interface ExtractionMenu {
    int NEXT_BUTTON_ID = 0;

    @Nullable
    Extraction vpu$getExtraction();
}