package com.rangan;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class TopKHeapTest {

    private static TopKHeap.FileEntry f(String name, long size) {
        return new TopKHeap.FileEntry(name, size);
    }

    @Test
    void emptyHeapGivesEmptyList() {
        TopKHeap heap = new TopKHeap(10);
        assertTrue(heap.toSortedList().isEmpty());
    }

    @Test
    void fewerThanKKeepsEverything() {
        TopKHeap heap = new TopKHeap(10);
        heap.offer(f("a", 5));
        heap.offer(f("b", 9));
        heap.offer(f("c", 1));
        assertEquals(3, heap.toSortedList().size());
    }

    @Test
    void keepsOnlyTheKBiggest() {
        TopKHeap heap = new TopKHeap(3);
        for (int i = 1; i <= 10; i++) heap.offer(f("f" + i, i));
        List<TopKHeap.FileEntry> out = heap.toSortedList();
        assertEquals(3, out.size());
        assertEquals(10L, out.get(0).size());
        assertEquals(9L, out.get(1).size());
        assertEquals(8L, out.get(2).size());
    }

    @Test
    void resultIsSortedBiggestFirst() {
        TopKHeap heap = new TopKHeap(5);
        long[] sizes = {50, 10, 40, 20, 30};
        for (long s : sizes) heap.offer(f("x", s));
        List<TopKHeap.FileEntry> out = heap.toSortedList();
        for (int i = 1; i < out.size(); i++) {
            assertTrue(out.get(i - 1).size() >= out.get(i).size());
        }
    }

    @Test
    void allEqualSizesStillKeepsExactlyK() {
        TopKHeap heap = new TopKHeap(2);
        for (int i = 0; i < 5; i++) heap.offer(f("same" + i, 7));
        assertEquals(2, heap.toSortedList().size());
    }

    @Test
    void kOfZeroKeepsNothing() {
        TopKHeap heap = new TopKHeap(0);
        heap.offer(f("a", 100));
        assertTrue(heap.toSortedList().isEmpty());
    }

    @Test
    void worksOnAscendingAndDescendingInput() {
        TopKHeap asc = new TopKHeap(3);
        TopKHeap desc = new TopKHeap(3);
        for (int i = 1; i <= 100; i++) asc.offer(f("a", i));
        for (int i = 100; i >= 1; i--) desc.offer(f("d", i));
        assertEquals(100L, asc.toSortedList().get(0).size());
        assertEquals(100L, desc.toSortedList().get(0).size());
    }

    // The flex test: compare against the obvious brute-force answer
    @Test
    void matchesBruteForceSortOnRandomData() {
        Random rng = new Random(42);
        int k = 10;
        TopKHeap heap = new TopKHeap(k);
        List<Long> all = new ArrayList<>();

        for (int i = 0; i < 5000; i++) {
            long size = rng.nextInt(1_000_000);
            all.add(size);
            heap.offer(f("r" + i, size));
        }

        all.sort((a, b) -> Long.compare(b, a));
        List<TopKHeap.FileEntry> out = heap.toSortedList();

        assertEquals(k, out.size());
        for (int i = 0; i < k; i++) {
            assertEquals(all.get(i).longValue(), out.get(i).size());
        }
    }
}