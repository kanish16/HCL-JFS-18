Question 2: Optional – Safe Student Search

Requirement: Use Optional to safely handle a student search that may return no result.

Implementation:

Used Optional<Student> to represent a potentially missing student.
Used filter() to search by student ID.
Used findFirst() to retrieve the matching student.
Used map() to convert the student into a display message.
Used orElse() to display a message when the student does not exist.

Concepts Covered:

Optional API
Null-Safe Programming
findFirst()
map()
orElse()