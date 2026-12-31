package com.wipro.talentnext.marks.api;

import com.wipro.talentnext.marks.domain.Mark;
import java.math.BigDecimal;

public record MarkResponse(Long id, Long studentId, Long courseId, String subject,
                           BigDecimal marksObtained, BigDecimal maximumMarks, String grade) {
    public static MarkResponse from(Mark mark) {
        return new MarkResponse(mark.getId(), mark.getStudentId(), mark.getCourseId(), mark.getSubject(),
                mark.getMarksObtained(), mark.getMaximumMarks(), mark.getGrade());
    }
}
