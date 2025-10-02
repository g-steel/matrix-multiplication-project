# CSC 310 Project 1

## Description
Practical implementations for Strassen's algorithm for matrix multiplication usually switch to the brute-force
method after the matrix sizes become smaller than some crossover point. Run an experiment to determine
such a crossover point for your personal machine.<br><br>
The goal here is to find a reasonable, and possibly optimal, array size for Strassen's to switch from a recursive
solution back to the brute force method.

## Running The Inputs
The program takes in the input format of:<br>
`"FileName" n`. <br>
Make sure your file is in csv format for the data to scan in correctly, and that there is a line break to separate the 
two matrices. The variable n is the exponent for the size of the matrices such that their dimensions are 2<sup>n</sup> X 
2<sup>n</sup>. While the code is running once it gets to the combined section it will prompt you to enter a number. 
This number will be where the Strassen's algorithm will switch to brute force.


There are no Makefiles. 

## Conclusions
Looking at matrices of size 2<sup>9</sup>, I found that the cut-off should be around 8 since the timing after would not 
be that big of a difference after looking at 20 trials of different cut-off points. 


