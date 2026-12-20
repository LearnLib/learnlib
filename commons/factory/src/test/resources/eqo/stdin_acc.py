#!/usr/bin/env python3
import sys

def main():
    first_line = sys.stdin.readline().strip()
    tokens = first_line.split()

    if tokens and tokens[0] == "mock-model-format":
        joined_args = "-".join(tokens[1:])
        print(f"{joined_args}|false")
        sys.exit(0)
    else:
        sys.exit(1)

if __name__ == "__main__":
    main()
