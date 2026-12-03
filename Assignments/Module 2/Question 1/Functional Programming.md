Question 1: Stream API – Student Performance Statistics

Requirement: Build a Stream pipeline to calculate the number of passed students, highest mark, and average mark.

Implementation:

Used stream() to process student records.
Used filter() to select students scoring 50 or above.
Used count() to calculate the number of passed students.
Used mapToDouble() to extract student marks.
Used summaryStatistics() to calculate performance statistics.
Used getMax() to retrieve the highest mark.
Used getAverage() to calculate the average mark.

Concepts Covered:

Stream API
Intermediate Operations
Terminal Operations
DoubleStream
DoubleSummaryStatistics