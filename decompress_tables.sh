#!/bin/bash
set -e

for f in p1Table.txt.gz symTableFlipUDSlice.txt.gz; do
    if [ -f "$f" ]; then
        gunzip -k "$f"
        echo "Decompressed $f"
    else
        echo "Missing $f"
        exit 1
    fi
done

echo "All tables ready."
