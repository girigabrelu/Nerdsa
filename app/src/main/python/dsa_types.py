"""Shared DSA node definitions, builders, and serializers for Nerpy's judge."""
from collections import deque


class ListNode:
    def __init__(self, val=0, next=None):
        self.val = val
        self.next = next

    def __repr__(self):
        return f"ListNode({self.val})"


class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right

    def __repr__(self):
        return f"TreeNode({self.val})"


class Node:
    """Graph node for problems like Clone Graph (#133)."""
    def __init__(self, val=0, neighbors=None):
        self.val = val
        self.neighbors = neighbors if neighbors is not None else []

    def __repr__(self):
        return f"Node({self.val})"


def build_linked_list(values, pos=-1):
    """Build a singly linked list from a Python list, optionally linking tail to index `pos`."""
    if not values:
        return None, []
    nodes = [ListNode(v) for v in values]
    for i in range(len(nodes) - 1):
        nodes[i].next = nodes[i + 1]
    if pos is not None and 0 <= pos < len(nodes):
        nodes[-1].next = nodes[pos]
    return nodes[0], nodes


def serialize_linked_list(head, max_nodes=10000):
    """Serialize a singly linked list safely even if it contains a cycle."""
    out = []
    seen = set()
    cur = head
    while cur is not None and len(out) < max_nodes:
        if id(cur) in seen:
            out.append(f"<cycle->{cur.val}>")
            break
        seen.add(id(cur))
        out.append(cur.val)
        cur = cur.next
    return out


def build_tree(values):
    """Build a binary tree from LeetCode-style level-order list (None for missing)."""
    if not values or values[0] is None:
        return None
    root = TreeNode(values[0])
    q = deque([root])
    i = 1
    while q and i < len(values):
        node = q.popleft()
        if i < len(values) and values[i] is not None:
            node.left = TreeNode(values[i])
            q.append(node.left)
        i += 1
        if i < len(values) and values[i] is not None:
            node.right = TreeNode(values[i])
            q.append(node.right)
        i += 1
    return root


def serialize_tree(root):
    """Serialize a binary tree back to trimmed level-order list."""
    if root is None:
        return []
    out = []
    q = deque([root])
    while q:
        node = q.popleft()
        if node is None:
            out.append(None)
        else:
            out.append(node.val)
            q.append(node.left)
            q.append(node.right)
    while out and out[-1] is None:
        out.pop()
    return out


def build_graph(adj_list):
    """Build an undirected graph from 1-indexed adjacency list; return node 1 (or None)."""
    if not adj_list:
        return None, {}
    n = len(adj_list)
    nodes = {i + 1: Node(i + 1) for i in range(n)}
    for i, nbrs in enumerate(adj_list):
        nodes[i + 1].neighbors = [nodes[v] for v in nbrs]
    return nodes[1], nodes


def serialize_graph(node):
    """Serialize a connected graph back to sorted 1-indexed adjacency list."""
    if node is None:
        return []
    visited = {}
    q = deque([node])
    visited[node.val] = node
    while q:
        cur = q.popleft()
        for nb in cur.neighbors:
            if nb.val not in visited:
                visited[nb.val] = nb
                q.append(nb)
    if not visited:
        return []
    max_val = max(visited.keys())
    return [sorted(nb.val for nb in visited[i].neighbors) if i in visited else [] for i in range(1, max_val + 1)]
