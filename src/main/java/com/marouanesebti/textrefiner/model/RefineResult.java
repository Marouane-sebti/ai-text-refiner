package com.marouanesebti.textrefiner.model;

import java.util.List;

public record RefineResult(String refinedText, List<String> changes) {
}
