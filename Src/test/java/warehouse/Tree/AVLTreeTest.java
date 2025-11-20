package warehouse.Tree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AVLTreeTest {

    private AVLTree<Integer, String> tree;

    @BeforeEach
    void setUp() {
        tree = new AVLTree<>();
    }

    // --- Inserção normal ---
    @Test
    void testInsertAndInOrderTraversal() {
        tree.insert(5, "A");
        tree.insert(3, "B");
        tree.insert(7, "C");

        List<String> values = tree.inOrderTraversal();
        assertEquals(List.of("B","A","C"), values);
    }

    // --- Inserção de duplicados ---
    @Test
    void testInsertDuplicates() {
        tree.insert(5, "A");
        tree.insert(5, "B");
        tree.insert(5, "C");

        List<String> values = tree.inOrderTraversal();
        assertEquals(List.of("A","B","C"), values);
    }

    // --- Inserção null ---
    @Test
    void testInsertNullThrows() {
        assertThrows(NullPointerException.class, () -> tree.insert(null, "X"));
        assertThrows(NullPointerException.class, () -> tree.insert(1, null));
    }

    // --- Travessia de árvore vazia ---
    @Test
    void testInOrderEmptyTree() {
        List<String> values = tree.inOrderTraversal();
        assertTrue(values.isEmpty());
    }

    // --- Range search ---
    @Test
    void testRangeSearchNormal() {
        tree.insert(1, "A");
        tree.insert(3, "B");
        tree.insert(5, "C");
        tree.insert(7, "D");

        List<String> results = tree.rangeSearch(2,6);
        assertEquals(List.of("B","C"), results);
    }

    @Test
    void testRangeSearchEmpty() {
        tree.insert(1, "A");
        tree.insert(3, "B");

        List<String> results = tree.rangeSearch(5,10);
        assertTrue(results.isEmpty());
    }

    @Test
    void testRangeSearchInvalidInterval() {
        assertThrows(IllegalArgumentException.class, () -> tree.rangeSearch(5,1));
    }

    // --- Balanceamento e rotações ---
    @Test
    void testRotationsLeftRight() {
        // Inserção que causa rotações
        tree.insert(30, "A");
        tree.insert(20, "B");
        tree.insert(25, "C"); // Left-Right

        List<String> sorted = tree.inOrderTraversal();
        assertEquals(List.of("B","C","A"), sorted);
    }

    @Test
    void testRotationsRightLeft() {
        tree.insert(20, "A");
        tree.insert(30, "B");
        tree.insert(25, "C"); // Right-Left

        List<String> sorted = tree.inOrderTraversal();
        assertEquals(List.of("A","C","B"), sorted);
    }

    @Test
    void testHeightAfterInsertions() {
        assertEquals(0, tree.height());
        tree.insert(10,"A");
        assertEquals(1, tree.height());
        tree.insert(5,"B");
        tree.insert(15,"C");
        assertEquals(2, tree.height());
        tree.insert(2,"D");
        tree.insert(1,"E");
        assertTrue(tree.height() <= 4); // árvore balanceada
    }

    // --- Stress test pequeno ---
    @Test
    void testManyInsertions() {
        for(int i=1;i<=100;i++) {
            tree.insert(i,"V"+i);
        }
        List<String> values = tree.inOrderTraversal();
        assertEquals(100, values.size());
        assertEquals("V1", values.get(0));
        assertEquals("V100", values.get(99));
        assertTrue(tree.height() <= 15); // log2(100) ~ 7, mas AVL é balanceada
    }
}