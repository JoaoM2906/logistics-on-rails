package warehouse.Tree;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generic implementation of an AVL (balanced binary search) tree.
 * <p>
 * Keys are stored in sorted order according to {@link Comparable#compareTo(Object)}.
 * Duplicate keys are supported: each node stores a {@link List} of values for that key.
 *
 * @param <K> key type (must be {@link Comparable})
 * @param <V> value type
 */
public class AVLTree<K extends Comparable<K>, V> {

    /**
     * Internal node representation for the AVL tree.
     * <p>
     * This class is intentionally private and static so that the implementation
     * details of the tree are fully encapsulated.
     */
    private static final class AVLNode<K, V> {
        private final K key;
        private final List<V> values = new ArrayList<>();
        private AVLNode<K, V> left;
        private AVLNode<K, V> right;
        private int height;

        /**
         * Creates a new node containing a single key-value pair.
         *
         * @param key   non-null key
         * @param value value associated with the key
         */
        private AVLNode(K key, V value) {
            this.key = Objects.requireNonNull(key, "key must not be null");
            this.values.add(value);
            this.height = 1; // leaf node has height 1 in this implementation
        }
    }

    private AVLNode<K, V> root;

    /**
     * Inserts a key-value pair into the tree.
     * <p>
     * If the key does not exist yet, a new node is created.
     * If the key already exists, the value is appended to that node's value list
     * (duplicate keys are allowed at the logical level).
     *
     * @param key   non-null key to insert
     * @param value value to associate with the key (may be null)
     * @throws NullPointerException if {@code key} is null
     */
    public void insert(K key, V value) {
        if (key == null || value == null) {
            throw new NullPointerException("Key or value cannot be null");
        }
        root = insertRec(root, key, value);
    }

    private AVLNode<K, V> insertRec(AVLNode<K, V> node, K key, V value) {
        if (node == null) {
            return new AVLNode<>(key, value);
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insertRec(node.left, key, value);
        } else if (cmp > 0) {
            node.right = insertRec(node.right, key, value);
        } else {
            // Duplicate key: we keep the existing node and just accumulate the value.
            node.values.add(value);
            // Tree shape did not change, so no need to rebalance this branch.
            return node;
        }

        updateHeight(node);
        return balance(node);
    }

    /**
     * Returns all values whose keys lie in the inclusive range {@code [low, high]}.
     * <p>
     * The result list is ordered by key and, for duplicate keys, by insertion order.
     *
     * @param low  lower bound (inclusive, non-null)
     * @param high upper bound (inclusive, non-null)
     * @return list of values whose keys are in the given range
     * @throws NullPointerException     if {@code low} or {@code high} is null
     * @throws IllegalArgumentException if {@code low.compareTo(high) > 0}
     */
    public List<V> rangeSearch(K low, K high) {
        Objects.requireNonNull(low, "low must not be null");
        Objects.requireNonNull(high, "high must not be null");
        if (low.compareTo(high) > 0) {
            throw new IllegalArgumentException("low must be <= high");
        }

        List<V> result = new ArrayList<>();
        rangeSearchRec(root, low, high, result);
        return result;
    }

    private void rangeSearchRec(AVLNode<K, V> node, K low, K high, List<V> result) {
        if (node == null) {
            return;
        }

        int cmpLow = low.compareTo(node.key);
        int cmpHigh = high.compareTo(node.key);

        // Only explore left subtree if there might be keys >= low.
        if (cmpLow < 0) {
            rangeSearchRec(node.left, low, high, result);
        }
        // Include this node if it lies within [low, high].
        if (cmpLow <= 0 && cmpHigh >= 0) {
            result.addAll(node.values);
        }
        // Only explore right subtree if there might be keys <= high.
        if (cmpHigh > 0) {
            rangeSearchRec(node.right, low, high, result);
        }
    }

    /**
     * Returns the height of the tree.
     * <p>
     * By convention in this implementation:
     * <ul>
     *     <li>an empty tree has height {@code 0}</li>
     *     <li>a leaf node has height {@code 1}</li>
     * </ul>
     *
     * @return height of the tree, or 0 if the tree is empty
     */
    public int height() {
        return height(root);
    }

    private int height(AVLNode<K, V> n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(AVLNode<K, V> n) {
        n.height = Math.max(height(n.left), height(n.right)) + 1;
    }

    /**
     * Computes the balance factor of a node using the convention:
     * <pre>
     * BF(node) = height(right subtree) - height(left subtree)
     * </pre>
     * A negative value means the node is left-heavy, positive means right-heavy.
     */
    private int balanceFactor(AVLNode<K, V> n) {
        return height(n.right) - height(n.left);
    }

    /**
     * Restores AVL balance at the given node if necessary by performing
     * the appropriate single or double rotations.
     */
    private AVLNode<K, V> balance(AVLNode<K, V> n) {
        int bf = balanceFactor(n);

        // Left-heavy subtree
        if (bf < -1) {
            // Left-Right case: first rotate left on left child
            if (balanceFactor(n.left) > 0) {
                n.left = rotateLeft(n.left);
            }
            // Left-Left case or after LR fix: rotate right on current node
            n = rotateRight(n);

            // Right-heavy subtree
        } else if (bf > 1) {
            // Right-Left case: first rotate right on right child
            if (balanceFactor(n.right) < 0) {
                n.right = rotateRight(n.right);
            }
            // Right-Right case or after RL fix: rotate left on current node
            n = rotateLeft(n);
        }

        return n;
    }

    /**
     * Performs a single right rotation on the given subtree.
     *
     * @param y root of the subtree to rotate
     * @return new root of the rotated subtree
     */
    private AVLNode<K, V> rotateRight(AVLNode<K, V> y) {
        AVLNode<K, V> x = y.left;
        y.left = x.right;
        x.right = y;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    /**
     * Performs a single left rotation on the given subtree.
     *
     * @param x root of the subtree to rotate
     * @return new root of the rotated subtree
     */
    private AVLNode<K, V> rotateLeft(AVLNode<K, V> x) {
        AVLNode<K, V> y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    /**
     * Performs an in-order traversal of the tree and returns
     * a list of all values in sorted key order.
     *
     * @return list of all values in the tree
     */
    public List<V> inOrderTraversal() {
        List<V> result = new ArrayList<>();
        inOrderTraversal(root, result);
        return result;
    }

    private void inOrderTraversal(AVLNode<K, V> node, List<V> acc) {
        if (node == null) {
            return;
        }

        // 1. left
        inOrderTraversal(node.left, acc);

        // 2. node itself
        acc.addAll(node.values);

        // 3. right
        inOrderTraversal(node.right, acc);
    }

}
