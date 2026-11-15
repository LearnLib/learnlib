#!/usr/bin/env python3
import sys

def main():
    if len(sys.argv) > 1 and sys.argv[1] == "digraph g {\n\n\n}\n":
        print("S a R / true")
        sys.exit(0)
    else:
        sys.exit(1)

if __name__ == "__main__":
    main()
