package ua.lab10.tree;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.logging.Logger;

public class RedBlackTree<T extends Comparable<? super T>>
        implements Iterable<T> {
    private static final Logger LOG =
            Logger.getLogger(RedBlackTree.class.getName());
    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static final class Node<T> {
        T key;
        boolean color;
        Node<T> left;
        Node<T> right;
        Node<T> parent;

        Node(T key, boolean color, Node<T> nil) {
            this.key = key;
            this.color = color;
            this.left = nil;
            this.right = nil;
            this.parent = nil;
        }
    }

    private final Node<T> nil;
    private Node<T> root;
    private int size;

    public RedBlackTree() {
        nil = new Node<>(null, BLACK, null);
        nil.left = nil;
        nil.right = nil;
        nil.parent = nil;
        root = nil;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        LOG.finer(() -> "clear(), " + size + " nodes dropped");
        root = nil;
        size = 0;
    }

    public boolean contains(T key) {
        return find(key) != nil;
    }

    public List<T> searchPath(T key) {
        Objects.requireNonNull(key, "key");
        List<T> path = new ArrayList<>();
        Node<T> cur = root;
        while (cur != nil) {
            path.add(cur.key);
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                break;
            }
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return path;
    }

    public T min() {
        if (root == nil) {
            throw new NoSuchElementException("tree is empty");
        }
        return minimum(root).key;
    }

    public T max() {
        if (root == nil) {
            throw new NoSuchElementException("tree is empty");
        }
        Node<T> cur = root;
        while (cur.right != nil) {
            cur = cur.right;
        }
        return cur.key;
    }

    public int height() {
        return height(root);
    }

    private int height(Node<T> node) {
        if (node == nil) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    public int blackHeight() {
        int count = 0;
        for (Node<T> cur = root; cur != nil; cur = cur.left) {
            if (cur.color == BLACK) {
                count++;
            }
        }
        return count;
    }

    private Node<T> find(T key) {
        Objects.requireNonNull(key, "key");
        Node<T> cur = root;
        while (cur != nil) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                return cur;
            }
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return nil;
    }

    private Node<T> minimum(Node<T> node) {
        while (node.left != nil) {
            node = node.left;
        }
        return node;
    }

    private void rotateLeft(Node<T> x) {
        LOG.finest(() -> "rotate left at " + x.key);
        Node<T> y = x.right;
        x.right = y.left;
        if (y.left != nil) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == nil) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node<T> y) {
        LOG.finest(() -> "rotate right at " + y.key);
        Node<T> x = y.left;
        y.left = x.right;
        if (x.right != nil) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == nil) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        x.right = y;
        y.parent = x;
    }

    public boolean add(T key) {
        Objects.requireNonNull(key, "key");
        Node<T> parent = nil;
        Node<T> cur = root;
        int cmp = 0;
        while (cur != nil) {
            parent = cur;
            cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                LOG.finer(() -> "add(" + key + "): already present");
                return false;
            }
            cur = cmp < 0 ? cur.left : cur.right;
        }

        Node<T> node = new Node<>(key, RED, nil);
        node.parent = parent;
        if (parent == nil) {
            root = node;
        } else if (cmp < 0) {
            parent.left = node;
        } else {
            parent.right = node;
        }
        size++;
        fixAfterInsert(node);
        LOG.finer(() -> "add(" + key + "): inserted, size " + size);
        return true;
    }

    private void fixAfterInsert(Node<T> z) {
        while (z.parent.color == RED) {
            Node<T> parent = z.parent;
            Node<T> grand = parent.parent;
            if (parent == grand.left) {
                Node<T> uncle = grand.right;
                if (uncle.color == RED) {
                    parent.color = BLACK;
                    uncle.color = BLACK;
                    grand.color = RED;
                    z = grand;
                } else {
                    if (z == parent.right) {
                        z = parent;
                        rotateLeft(z);
                        parent = z.parent;
                    }

                    parent.color = BLACK;
                    grand.color = RED;
                    rotateRight(grand);
                }
            } else {
                Node<T> uncle = grand.left;
                if (uncle.color == RED) {
                    parent.color = BLACK;
                    uncle.color = BLACK;
                    grand.color = RED;
                    z = grand;
                } else {
                    if (z == parent.left) {
                        z = parent;
                        rotateRight(z);
                        parent = z.parent;
                    }
                    parent.color = BLACK;
                    grand.color = RED;
                    rotateLeft(grand);
                }
            }
        }
        root.color = BLACK;
    }

    public boolean remove(T key) {
        Node<T> z = find(key);
        if (z == nil) {
            LOG.finer(() -> "remove(" + key + "): not found");
            return false;
        }

        Node<T> y = z;
        boolean removedColor = y.color;
        Node<T> x;
        if (z.left == nil) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == nil) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            removedColor = y.color;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }
        size--;

        if (removedColor == BLACK) {
            fixAfterRemove(x);
        }
        nil.parent = nil;
        LOG.finer(() -> "remove(" + key + "): removed, size " + size);
        return true;
    }

    private void transplant(Node<T> u, Node<T> v) {
        if (u.parent == nil) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        v.parent = u.parent;
    }

    private void fixAfterRemove(Node<T> x) {
        while (x != root && x.color == BLACK) {
            if (x == x.parent.left) {
                Node<T> w = x.parent.right;
                if (w.color == RED) {
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }
                if (w.left.color == BLACK && w.right.color == BLACK) {
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.right.color == BLACK) {
                        w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = x.parent.right;
                    }

                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.right.color = BLACK;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {
                Node<T> w = x.parent.left;
                if (w.color == RED) {
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }
                if (w.right.color == BLACK && w.left.color == BLACK) {
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.left.color == BLACK) {
                        w.right.color = BLACK;
                        w.color = RED;
                        rotateLeft(w);
                        w = x.parent.left;
                    }
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.left.color = BLACK;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }
        x.color = BLACK;
    }

    public List<T> inOrder() {
        List<T> result = new ArrayList<>(size);
        inOrder(root, result::add);
        return result;
    }

    public List<T> preOrder() {
        List<T> result = new ArrayList<>(size);
        preOrder(root, result::add);
        return result;
    }

    public List<T> postOrder() {
        List<T> result = new ArrayList<>(size);
        postOrder(root, result::add);
        return result;
    }

    public List<T> levelOrder() {
        List<T> result = new ArrayList<>(size);
        if (root == nil) {
            return result;
        }
        Deque<Node<T>> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Node<T> node = queue.poll();
            result.add(node.key);
            if (node.left != nil) {
                queue.add(node.left);
            }
            if (node.right != nil) {
                queue.add(node.right);
            }
        }
        return result;
    }

    private void inOrder(Node<T> node, Consumer<T> action) {
        if (node != nil) {
            inOrder(node.left, action);
            action.accept(node.key);
            inOrder(node.right, action);
        }
    }

    private void preOrder(Node<T> node, Consumer<T> action) {
        if (node != nil) {
            action.accept(node.key);
            preOrder(node.left, action);
            preOrder(node.right, action);
        }
    }

    private void postOrder(Node<T> node, Consumer<T> action) {
        if (node != nil) {
            postOrder(node.left, action);
            postOrder(node.right, action);
            action.accept(node.key);
        }
    }

    @Override
    public Iterator<T> iterator() {
        return inOrder().iterator();
    }

    @Override
    public String toString() {
        return inOrder().toString();
    }

    public void checkInvariants() {
        if (nil.color != BLACK) {
            throw new IllegalStateException("NIL leaf is not black");
        }
        if (root.color != BLACK) {
            throw new IllegalStateException("root " + root.key + " is red");
        }
        if (root != nil && root.parent != nil) {
            throw new IllegalStateException("root " + root.key
                    + " has a parent");
        }
        int[] count = {0};
        checkNode(root, null, null, count);
        if (count[0] != size) {
            throw new IllegalStateException("size is " + size
                    + " but the tree holds " + count[0] + " nodes");
        }
    }

    public boolean isValid() {
        try {
            checkInvariants();
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    private int checkNode(Node<T> node, T low, T high, int[] count) {
        if (node == nil) {
            return 0;
        }
        count[0]++;
        boolean tooSmall = low != null && node.key.compareTo(low) <= 0;
        boolean tooBig = high != null && node.key.compareTo(high) >= 0;
        if (tooSmall || tooBig) {
            throw new IllegalStateException(
                    "search order broken at " + node.key);
        }
        boolean redChild = node.left.color == RED || node.right.color == RED;
        if (node.color == RED && redChild) {
            throw new IllegalStateException("red node " + node.key
                    + " has a red child");
        }
        boolean leftLink = node.left == nil || node.left.parent == node;
        boolean rightLink = node.right == nil || node.right.parent == node;
        if (!leftLink || !rightLink) {
            throw new IllegalStateException(
                    "broken parent link below " + node.key);
        }
        int leftBlack = checkNode(node.left, low, node.key, count);
        int rightBlack = checkNode(node.right, node.key, high, count);
        if (leftBlack != rightBlack) {
            throw new IllegalStateException("black heights differ below "
                    + node.key
                    + ": " + leftBlack + " on the left, "
                    + rightBlack + " on the right");
        }
        return leftBlack + (node.color == BLACK ? 1 : 0);
    }

    private String label(Node<T> node) {
        return node.key + (node.color == RED ? "R" : "B");
    }

    public String draw() {
        if (root == nil) {
            return "(empty tree)";
        }

        List<Node<T>> nodes = new ArrayList<>(size);
        collectInOrder(root, nodes);
        int column = 0;
        for (Node<T> node : nodes) {
            column = Math.max(column, label(node).length());
        }
        column++;
        Map<Node<T>, Integer> centers = new HashMap<>();
        for (int i = 0; i < nodes.size(); i++) {
            centers.put(nodes.get(i), i * column + column / 2);
        }

        int levels = height();
        char[][] rows = new char[2 * levels - 1][nodes.size() * column];
        for (char[] row : rows) {
            Arrays.fill(row, ' ');
        }
        drawNode(root, 0, rows, centers);

        int margin = Integer.MAX_VALUE;
        for (char[] row : rows) {
            String line = new String(row);
            if (!line.isBlank()) {
                int indent = line.length() - line.stripLeading().length();
                margin = Math.min(margin, indent);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(new String(rows[i]).substring(margin).stripTrailing());
        }
        return sb.toString();
    }

    private void collectInOrder(Node<T> node, List<Node<T>> out) {
        if (node != nil) {
            collectInOrder(node.left, out);
            out.add(node);
            collectInOrder(node.right, out);
        }
    }

    private void drawNode(Node<T> node, int depth, char[][] rows,
                          Map<Node<T>, Integer> centers) {
        int center = centers.get(node);
        String text = label(node);
        char[] labelRow = rows[2 * depth];
        int start = center - (text.length() - 1) / 2;
        for (int i = 0; i < text.length(); i++) {
            labelRow[start + i] = text.charAt(i);
        }
        if (node.left == nil && node.right == nil) {
            return;
        }

        char[] linkRow = rows[2 * depth + 1];
        int from = node.left != nil ? centers.get(node.left) : center;
        int to = node.right != nil ? centers.get(node.right) : center;
        for (int i = from; i <= to; i++) {
            linkRow[i] = '-';
        }
        if (node.left != nil) {
            linkRow[from] = '/';
            drawNode(node.left, depth + 1, rows, centers);
        }
        if (node.right != nil) {
            linkRow[to] = '\\';
            drawNode(node.right, depth + 1, rows, centers);
        }
        linkRow[center] = '+';
    }

    public String drawSideways() {
        if (root == nil) {
            return "(empty tree)";
        }
        StringBuilder sb = new StringBuilder(label(root));
        appendChildren(root, "", sb);
        return sb.toString();
    }

    private void appendChildren(Node<T> node, String prefix, StringBuilder sb) {
        List<Node<T>> children = new ArrayList<>(2);
        List<String> sides = new ArrayList<>(2);
        if (node.left != nil) {
            children.add(node.left);
            sides.add("L");
        }
        if (node.right != nil) {
            children.add(node.right);
            sides.add("R");
        }
        for (int i = 0; i < children.size(); i++) {
            boolean last = i == children.size() - 1;
            Node<T> child = children.get(i);
            sb.append('\n').append(prefix).append(last ? "`-- " : "+-- ")
                    .append(sides.get(i)).append(": ").append(label(child));
            appendChildren(child, prefix + (last ? "    " : "|   "), sb);
        }
    }
}
