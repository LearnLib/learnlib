#!/usr/bin/env python3
import sys

def main():
    if len(sys.argv) > 1 and sys.argv[1] == "mock-model-format":
        extra_args = sys.argv[2:]
        forward = "-".join(extra_args)
        reverse = "-".join(extra_args[::-1])

        print(f"{forward}|{reverse}")
        sys.exit(0)
    else:
        sys.exit(1)

if __name__ == "__main__":
    main()
