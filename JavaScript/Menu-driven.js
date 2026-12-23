
function displayMenu() {
    let choice = prompt(
        "1. Add Two Numbers\n" +
        "2. Check Even or Odd\n" +
        "3. Multiply and Check Result\n" +
        "4. Exit\n" +
        "Enter your choice:"
    );

    switch (choice) {

        case "1":
            let a = Number(prompt("Enter first number:"));
            let b = Number(prompt("Enter second number:"));

            let add = (x, y) => x + y;

            function showSum(result) {
                alert("Sum = " + result);
            }

            showSum(add(a, b));
            displayMenu();
            break;

        case "2":
            let num = Number(prompt("Enter a number:"));

            let check = function(n) {
                if (n % 2 === 0) {
                    alert("Even Number");
                } else {
                    alert("Odd Number");
                }
            };

            check(num);
            displayMenu();
            break;

        case "3":
            let x = Number(prompt("Enter first number:"));
            let y = Number(prompt("Enter second number:"));

            let multiply = (a, b) => a * b;

            let result = multiply(x, y);

            let checkResult = function(value) {
                if (value > 100) {
                    alert("Result is greater than 100");
                } else {
                    alert("Result is not greater than 100");
                }
            };

            checkResult(result);
            displayMenu();
            break;

        case "4":
            alert("Thank You!");
            break;

        default:
            alert("Invalid Choice");
            displayMenu();
    }
}

displayMenu();
