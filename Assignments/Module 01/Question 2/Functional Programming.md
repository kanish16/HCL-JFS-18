Question 2: Predicate, Function, and Consumer

Requirement: Use Predicate to filter students scoring 50 or above. Use Function to convert each student into a display string and Consumer to print the result.

Implementation:

Predicate<Student>
Checks whether a student's marks are greater than or equal to 50.
Returns true for students who pass and false otherwise.
Function<Student, String>
Converts a Student object into a formatted display string.
Consumer<String>
Accepts the formatted string and prints it.

Concepts Covered:

Functional Interfaces
Lambda Expressions
Predicate
Function
Consumer
Method References