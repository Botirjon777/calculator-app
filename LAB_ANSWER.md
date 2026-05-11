# Lab Answer - Hardest Technical Issue

The hardest technical issue I faced during this project was implementing a robust expression evaluation system that correctly handles operator precedence (e.g., ensuring multiplication happens before addition) while strictly following the "Part 3" advanced requirements.

Initially, the calculator used simple sequential logic (left-to-right evaluation), which was easy to implement but failed on expressions like 2 + 2 * 2 (producing 8 instead of 6). To solve this for the final version, I implemented the Shunting-yard algorithm. 

This required:
1. Converting the infix expression string (e.g., "2 + 2 * 2") into a Postfix/Reverse Polish Notation (RPN) stack.
2. Managing operator precedence levels (Multiplication/Division higher than Addition/Subtraction).
3. Handling edge cases like multiple operators or decimal points without causing crashes.

By separating the UI input from the mathematical evaluation engine, I was able to ensure that the calculator remains responsive and mathematically accurate across all operations, including the custom "num" (power) function.
