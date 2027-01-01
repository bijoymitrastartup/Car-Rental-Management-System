# Car-Rental-Management-System

Java-based Car Rental Management System

Course Code : CSE 282.4
## Team Members

<table>
    <tr>
        <th>Serial No.</th>
        <th>Name</th>
        <th>Student ID</th>
    </tr>
    <tr>
        <td>01</td>
        <td>Bijoy Mitra</td>
        <td>2024200000065</td>
    </tr>
    <tr>
        <td>02</td>
        <td>Emon Sarkar</td>
        <td>2023100000613</td>
    </tr>
    <tr>
        <td>03</td>
        <td>Avijit Dey</td>
        <td>2024200000125</td>
    </tr>
    <tr>
        <td>04</td>
        <td>Puspita Chanda Jhum</td>
        <td>2024200000059</td>
    </tr>
    <tr>
        <td>05</td>
        <td>Nusrat Jahan Mim</td>
        <td>2024200000523</td>
    </tr>
</table>

### project Overview : 
The Car-Rental-Management-System is a Java Swing based application design to manage customers,Vehicles,Rental booking,Returns and Payments efficiently.It uses file handiling for data storage and follows Object-Oriented Programming(OOP) principles.

The Car Rental Management System helps a car rental business manage its daily rental activies through a desktop application. In simple words : This System makes it easier to manage customers,cars,booking,returns and payments in one applications.

### How OOP work here : 
In my Car-Rental-Management-System Object-Oriented Programming(OOP) helps organize the code into classes and objects . It makes the system easier to develop,manage and maintain.

### The four main OOP principles work here :

<table>
    <tr>
        <th>OOP Principle</th>
        <th>Implementation</th>
    </tr>
    <tr>
        <td>Encapsulation</td>
        <td>Using private variables and getter/setter methods in classes like Customer and Vehicle.</td>
    </tr>
    <tr>
        <td>Inheritance</td>
        <td>Car inherits common properties and methods from the Vehicle class.</td>
    </tr>
    <tr>
        <td>Abstraction</td>
        <td>Using an abstract Vehicle class and the Rentable interface to define common functionalities.</td>
    </tr>
    <tr>
        <td>Polymorphism</td>
        <td>Overriding methods in child classes to provide different implementations of common methods.</td>
    </tr>
</table>

### Methodology :
1. Requirements Analysis : At first we identify the main requirements and features of the system .
2. System Design : Then organize the application into classes and packages .
3. GUI Development : Create the graphical interface using Java Swing .
4. Implementation : Develop customer,rental,vehicle and payment features . 
5. OOP Implementation : Apply Encapsulation , Inheritance , Abstraction and Polymorphism .
6. File Handling : Store and Retrive application data using files.
7. Testing : Test the application to ensure its features work correctly .

### Package Descriptions :

<table>
    <tr>
        <th>Package</th>
        <th>Description</th>
    </tr>
    <tr>
        <td>main</td>
        <td>Contains the main class to start the application.</td>
    </tr>
    <tr>
        <td>model</td>
        <td>Contains the main classes, interfaces, and enum representing system entities.</td>
    </tr>
    <tr>
        <td>gui</td>
        <td>Contains graphical user interface components built with Java Swing.</td>
    </tr>
    <tr>
        <td>service</td>
        <td>Handles business logic and system operations.</td>
    </tr>
    <tr>
        <td>data</td>
        <td>Manages application data in memory.</td>
    </tr>
    <tr>
        <td>file</td>
        <td>Handles file reading, writing, and data storage.</td>
    </tr>
    <tr>
        <td>exception</td>
        <td>Contains custom exception classes for error handling.</td>
    </tr>
    <tr>
        <td>util</td>
        <td>Contains reusable utility and validation methods.</td>
    </tr>
</table>

### Model Classes : 

<table>
    <tr>
        <th>Class / Interface</th>
        <th>Description</th>
    </tr>
    <tr>
        <td>User</td>
        <td>Abstract parent class for system users.</td>
    </tr>
    <tr>
        <td>Customer</td>
        <td>Stores customer information.</td>
    </tr>
    <tr>
        <td>Admin</td>
        <td>Represents the system administrator.</td>
    </tr>
    <tr>
        <td>Vehicle</td>
        <td>Abstract class containing common vehicle properties.</td>
    </tr>
    <tr>
        <td>Car</td>
        <td>Represents a car available for rental.</td>
    </tr>
    <tr>
        <td>Rental</td>
        <td>Stores rental booking and return information.</td>
    </tr>
    <tr>
        <td>Payment</td>
        <td>Stores rental payment information.</td>
    </tr>
    <tr>
        <td>Rentable</td>
        <td>Interface defining rental-related behavior.</td>
    </tr>
    <tr>
        <td>VehicleStatus</td>
        <td>Enum representing vehicle availability status.</td>
    </tr>
</table>

### GUI Package :

<table>
    <tr>
        <th>Class Name</th>
        <th>Description</th>
    </tr>
    <tr>
        <td>LoginFrame</td>
        <td>Provides the user login interface.</td>
    </tr>
    <tr>
        <td>DashboardFrame</td>
        <td>Displays the main application dashboard.</td>
    </tr>
    <tr>
        <td>CustomerPanel</td>
        <td>Manages customer information.</td>
    </tr>
    <tr>
        <td>VehiclePanel</td>
        <td>Manages vehicle information.</td>
    </tr>
    <tr>
        <td>RentalPanel</td>
        <td>Handles car rental operations.</td>
    </tr>
    <tr>
        <td>PaymentPanel</td>
        <td>Manages payment information.</td>
    </tr>
</table>

### Service Package :

<table>
    <tr>
        <th>Class Name</th>
        <th>Description</th>
    </tr>
    <tr>
        <td>AuthenticationService</td>
        <td>Handles user authentication.</td>
    </tr>
    <tr>
        <td>CustomerService</td>
        <td>Handles customer-related operations.</td>
    </tr>
    <tr>
        <td>VehicleService</td>
        <td>Handles vehicle-related operations.</td>
    </tr>
    <tr>
        <td>RentalService</td>
        <td>Handles rental booking and return operations.</td>
    </tr>
    <tr>
        <td>PaymentService</td>
        <td>Handles payment-related operations.</td>
    </tr>
</table>

### Data Package :

<table>
    <tr>
        <th>Class Name</th>
        <th>Description</th>
    </tr>
    <tr>
        <td>DataStore</td>
        <td>Maintains and manages application data in memory.</td>
    </tr>
</table>

### File Package :

<table>
    <tr>
        <th>Class Name</th>
        <th>Description</th>
    </tr>
    <tr>
        <td>FileHandler</td>
        <td>Handles reading and writing application data.</td>
    </tr>
    <tr>
        <td>FileConstants</td>
        <td>Defines file paths and storage constants.</td>
    </tr>
</table>

### Exception Package : 

<table>
    <tr>
        <th>Class Name</th>
        <th>Description</th>
    </tr>
    <tr>
        <td>InvalidInputException</td>
        <td>Handles invalid user input.</td>
    </tr>
    <tr>
        <td>VehicleNotAvailableException</td>
        <td>Handles vehicle unavailability errors.</td>
    </tr>
    <tr>
        <td>RentalNotFoundException</td>
        <td>Handles rental record not found errors.</td>
    </tr>
</table>

### Util Package : 

<table>
    <tr>
        <th>Class Name</th>
        <th>Description</th>
    </tr>
    <tr>
        <td>InputValidator</td>
        <td>Validates user input.</td>
    </tr>
    <tr>
        <td>DateUtil</td>
        <td>Provides date-related utility methods.</td>
    </tr>
</table>

### Conclusion : 
The Car-Rental-Management-system Provides a simple and efficient way to manage car rental activities . Its helps organize customer information, vehicle, records, rental booking, returns and payments . Through Java Swing, file handling and Object-Oriented Programming concepts, this project demonstrates the practical development of a desktop-based management system.
