package com.rangan;

import java.util.ArrayList;
import java.util.List;

public class TopKHeap {
    public record FileEntry(String path, long size) {}

    private final FileEntry[] heap; // the K biggest files seen so far
    private int count = 0;

    public TopKHeap(int k) {
        heap = new FileEntry[k];
    }

    public void offer(FileEntry e) {
        if (heap.length == 0) return;
        if (count < heap.length) {          // still room: add it
            heap[count] = e;
            siftUp(count);
            count++;
        } else if (e.size() > heap[0].size()) { // bigger than our smallest "big" file?
            heap[0] = e;                    // kick the smallest out
            siftDown(0);
        }
    }

    // New item may be smaller than its parent, so float it up
    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap[parent].size() <= heap[i].size()) break;
            swap(i, parent);
            i = parent;
        }
    }

    // Root may be bigger than its children, so sink it down
    private void siftDown(int i) {
        while (true) {
            int left = 2 * i + 1, right = 2 * i + 2, smallest = i;
            if (left < count && heap[left].size() < heap[smallest].size()) smallest = left;
            if (right < count && heap[right].size() < heap[smallest].size()) smallest = right;
            if (smallest == i) break;
            swap(i, smallest);
            i = smallest;
        }
    }

    private void swap(int a, int b) {
        FileEntry t = heap[a];
        heap[a] = heap[b];
        heap[b] = t;
    }

    public List<FileEntry> toSortedList() { // biggest first
        List<FileEntry> out = new ArrayList<>();
        for (int i = 0; i < count; i++) out.add(heap[i]);
        out.sort((a, b) -> Long.compare(b.size(), a.size()));
        return out;
    }
}