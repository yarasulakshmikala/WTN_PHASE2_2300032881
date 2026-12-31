package com.wipro.talentnext.marks.api;

import java.math.BigDecimal;
import java.util.List;

public record MarksSummary(Long studentId, BigDecimal totalMarks, BigDecimal maximumMarks,
                           BigDecimal percentage, String grade, List<MarkResponse> marks) {
}
