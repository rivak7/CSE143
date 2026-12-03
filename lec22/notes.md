# Huffman Coding (11/30)

Intro to the next (two-part) assignment: compressing a text file with a binary tree.

## Background
- **ASCII**: fixed-length codes. Originally 128 characters in 7 bits (the 8th was a **parity** bit); **extended ASCII** has 256, which fits in one byte (`00000000` to `11111111`). ASCII is a subset of UTF-8
- we assume every character is one 8-bit byte
- **compression** idea: allow **variable-length codes**, so frequent characters (e.g., `e`) get short codes and rare ones (e.g., `q`) get long ones
- Huffman makes a new code for each file, and only for characters that appear in it

## Building the tree (part 1)
The `HuffmanTree` constructor is passed an array of character frequencies.
1. make a leaf node for each character with a nonzero frequency
2. remove the two lowest-frequency trees and make them children of a new node whose frequency is their sum (first removed goes left, second goes right), then put it back
3. repeat until one tree remains (each step takes out two and puts back one)

- store the trees in a **priority queue**: a queue whose `remove` gives the smallest element. We're just clients; how it works is covered in CSE 373
- so the node class must implement `Comparable`, comparing frequencies
- Huffman trees aren't unique (e.g., swapping two children gives different but equally efficient codes), so follow the spec exactly

Example: A=4, B=2, C=6, D=5, E=8, F=1
```
F1 B2 A4 D5 C6 E8 -> 3(F,B) A4 D5 C6 E8 -> D5 C6 7(3,A) E8 -> 7 E8 11(D,C) -> 11 15(7,E) -> 26(11,15)

              26
           /      \
         11        15
        /  \      /  \
       D5  C6    7    E8
                / \
               3   A4
              / \
             F1  B2
```
- left = 0, right = 1; a character's code is its path from the root: A `101`, B `1001`, C `01`, D `00`, E `11`, F `1000`
- part 1 output: each character's ASCII value followed by its code

## Decoding (part 2)
- first reconstruct the tree from the code file; frequencies don't matter here (use 0 or -1)
- CAB encodes as `01` `101` `1001` -> `011011001`
- no separators needed due to the **prefix property**: no code is a prefix of another. It holds because characters are only at leaves (we build above them, never below)
- to decode: start at the root, read bits (0 = left, 1 = right) until you hit a leaf, print its character, and go back to the root

## Bit streams
- writing `0`/`1` as characters uses 8 bits each; with ~50% compression at best, the file would be 0.5 * 8 = 4x the original
- `BitOutputStream` (used by Encode) and `BitInputStream` (used by Decode) write/read bits compactly. Each has a constructor, `close`, and `writeBit`/`readBit`. We only call `readBit`; Decode opens and closes the stream
- `BitOutputStream` always writes a multiple of 8 bits, since files are whole bytes: 803 bits becomes 808, padded with 0s. With D = `00`, decoding would append extra D's

## Pseudo-EOF
- a made-up character one higher than the largest character value (256 here), written after the real characters
- add a leaf for it manually with frequency 1. Don't hardcode 256; use the frequency array's length
- when decoding, stop at its leaf and don't print it
- consider getting everything working without it first

## Files
1. `hamlet.txt`: original (196,197 bytes)
2. **MakeCode** (part 1): `.txt` -> `hamlet.code` (each character's ASCII value and code)
3. **Encode**: `.txt` + `.code` -> `hamlet.short` (~109,000 bytes). A **binary** file, not text, so it's gibberish in an editor
4. **Decode** (part 2): `.short` + `.code` -> `hamlet.new`, which must exactly match `hamlet.txt` (`diff hamlet.new hamlet.txt` prints nothing)

- `ls -l hamlet.*` (Mac) or `dir hamlet.*` (Windows) shows file sizes
- about half the size: worse than zip, but good for a simple algorithm
- to check your tree, put the example above in `test.txt` (no trailing newline; drop the F, since the pseudo-EOF takes its place): MakeCode gives `65` -> `101`, `66` -> `1001`, `256` -> `1000`

## Misc
- debugging: the priority queue doesn't display well in jGRASP; the writeup has hints, and lists the exact bits in `short.short`
- bonuses: 2 points for storing the code and compressed data in one file (like zip); 1 easy point for a secret message for the TAs
- final: traversals (6), BST from adding 7 names (4), collections mystery, collections programming (5, 10), binary trees (10, 20), `Comparable` class. Sample final, key, and cheat sheet are posted; a second sample final comes in section
