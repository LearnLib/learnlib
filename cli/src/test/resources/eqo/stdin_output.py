#!/usr/bin/env python3
import sys

def main():
    first_line = sys.stdin.readline().strip()
    tokens = first_line.split()

    if tokens and tokens[0] == "mock-model-format":
        extra_args = tokens[1:]
        forward = "-".join(extra_args)
        reverse = "-".join(extra_args[::-1])

        print(f"{forward}|{reverse}")
        sys.exit(0)
    else:
        sys.exit(1)

if __name__ == "__main__":
    main()
