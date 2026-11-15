#!/usr/bin/env python3
import sys

def main():
    if len(sys.argv) > 1 and sys.argv[1] == "mock-model-format":
        joined_args = "-".join(sys.argv[2:])
        print(f"{joined_args}|false")
        sys.exit(0)
    else:
        sys.exit(1)

if __name__ == "__main__":
    main()
