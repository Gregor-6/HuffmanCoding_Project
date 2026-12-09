## About

This is a project I created for my CS-2123 Data Structures course. 
It takes a .txt file as input and performs **Huffman Encoding** to reduce the file size to around **60% of the original size**.

## How to use

The easiest method to run the files is to **open the project folder in an IDE**. The IDE will handle compilation of the entire project and everything will work smoothly. It's also possible to run the project in a terminal, however this will require compiling the .java files into an output directory and running Main.java from there.

Once run, you will be prompted for a filepath. **Enter the name of the file you wish to compress** (ex: MyFile.txt). If in a folder within the project, make sure to navigate to that folder before inputting the filename (ex: Texts\MyFile.txt).

The project will output both a **compressed .bin file** and a **~copy.txt** file. The .bin file is the compressed version of your original .txt file, and the ~copy.txt file is a copy of your original file, reconstructed from the .bin file. The project will give updates as it compresses and details about the compression!

There are a few .txt files included with the project for ease of use.

> Example of use
!["Example of how to use compressor"](Images/ExampleUse.png)

## Program Details

The HuffmanCoding compression algorithm is a well-known compression algorithm that compresses by **constructing a Trie out of characters in the file**. This process consists of
    1. Using a map to count the number of occurrences of each character in the text
    2. Creating a PriorityQueue of all characters and their counts
    3. Popping the two elements with the smallest counts from the queue, constructing Nodes, and assigning their values to the Nodes.
    4. Setting the Nodes as children to a new Node instance, whose value is the sum of its childrens'.
    5. Putting the new parent Node into the PriorityQueue.
    6. Repeating steps 3-5 until only one element exists in the PriorityQueue (the root node).

The graph is traversed and leaf nodes are given values corresponding to the steps taken to reach them. Leaf nodes further down in the tree will be less common (since they were popped from the PriorityQueue first), and will receive longer codes. This keeps more common characters from receiving long codes, which would increase the size of the compressed file.

> Example of Trie

!["Explanation of Trie"](Images/TrieExplanation.png)

**The red numbers on the left are the address of the character after encoding.** Normally, computers use a character encoding reference chart to represent all characters. If we used the ASCII table, for example, then each character would take 8 bits to represent. 

By encoding using the trie in the picture above, we've found a way to represent each character with at max 3 bits. 

Since we assigned shorter codes to characters with higher frequencies (A having 1 bit and C having 2 bits), the actual average code length is:
0.4 * 1 + 0.3 * 2 + 0.2 * 3 + 0.1 * 3 = **1.9 bits!**, which is a compression ratio of only **~24% of the original bit count**.

Of course, the compression ratio grows as we introduce more characters (and therefore longer bit representations), but it's **normally around 60%** and is guaranteed to always be smaller than a file without Huffman Encoding.

> Other Details

Being a greedy algorithm (meaning that it takes the best option in the near future without considering long-term plans), Huffman Coding has a relatively small complexity. A complexity is how the time or space a program takes increases as the input size increases, in this case as the number of characters to encode increases. 

**Huffman Coding has a time complexity of O(nlog(n))**, with n being the number of unique characters to encode.
It has this because the most costly step of the encoding is constructing the trie. It requires popping the smallest two elements from the PriorityQueue n times, and popping an element takes log(n) time, so the complexity is O(n) * O(logn) = O(nlogn).

**Huffman Coding has a space complexity of O(n)**, with n being the number of unique characters to encode again. This is because there is 1 node created for each unique character. Taking parent nodes into account gives a total node count of 2n - 1, which simplifies to O(n) because n has the highest exponent of the equation and therefore controls the behavior (1 is a coefficient of n^0).

Made by Gregor Sixkiller, 2026
