// 数据结构与算法目录：基础 → 线性结构 → 树与图 → 排序 → 算法思想 → 工程与面试
window.NAV = [
  {
    id: 'basic', title: '① 打基础', desc: '怎么学、怎么估算复杂度、怎么把递归想清楚',
    children: [
      { title: '开始之前', children: [
        { title: '学习路线与刷题方法', path: 'basic/roadmap' },
        { title: '复杂度分析：大 O、均摊与数据规模反推', path: 'basic/complexity' },
        { title: '递归：调用栈、终止条件与递归树', path: 'basic/recursion' }
      ]}
    ]
  },
  {
    id: 'linear', title: '② 线性结构', desc: '数组、链表、栈与队列、哈希表、字符串：所有复杂结构的积木',
    children: [
      { title: '顺序与链式', children: [
        { title: '数组与动态数组', path: 'linear/array' },
        { title: '链表：指针操作与经典题', path: 'linear/linked-list' },
        { title: '栈、队列与单调栈', path: 'linear/stack-queue' }
      ]},
      { title: '查找与匹配', children: [
        { title: '哈希表：冲突、扩容与设计', path: 'linear/hash' },
        { title: '字符串匹配与 KMP', path: 'linear/string-match' }
      ]}
    ]
  },
  {
    id: 'tree', title: '③ 树与堆', desc: '从二叉树遍历到平衡树、B+ 树、堆、字典树与并查集',
    children: [
      { title: '二叉树与平衡树', children: [
        { title: '二叉树与遍历', path: 'tree/binary-tree' },
        { title: '二叉搜索树与 AVL 树', path: 'tree/bst-avl' },
        { title: '红黑树：性质、旋转与插入修复', path: 'tree/red-black' }
      ]},
      { title: '专用树结构', children: [
        { title: '堆与优先队列', path: 'tree/heap' },
        { title: 'B 树与 B+ 树', path: 'tree/b-tree' },
        { title: '字典树与并查集', path: 'tree/trie-union-find' }
      ]}
    ]
  },
  {
    id: 'graph', title: '④ 图', desc: '图的存储与遍历、最短路、最小生成树与拓扑排序',
    children: [
      { title: '图算法', children: [
        { title: '图的存储、DFS 与 BFS', path: 'graph/traversal' },
        { title: '最短路：Dijkstra、Bellman-Ford 与 Floyd', path: 'graph/shortest-path' },
        { title: '最小生成树与拓扑排序', path: 'graph/mst-topo' }
      ]}
    ]
  },
  {
    id: 'sort', title: '⑤ 排序与查找', desc: '从 O(n²) 到 O(n log n) 再到线性排序，以及写对二分查找',
    children: [
      { title: '排序', children: [
        { title: '简单排序与希尔排序', path: 'sort/simple' },
        { title: '归并排序与快速排序', path: 'sort/merge-quick' },
        { title: '线性排序与比较排序下界', path: 'sort/linear' }
      ]},
      { title: '查找', children: [
        { title: '二分查找：边界与变体', path: 'sort/binary-search' }
      ]}
    ]
  },
  {
    id: 'paradigm', title: '⑥ 算法思想', desc: '双指针、回溯、贪心与动态规划：把题目归到会做的模型上',
    children: [
      { title: '枚举与剪枝', children: [
        { title: '双指针、滑动窗口与前缀和', path: 'paradigm/two-pointers' },
        { title: '回溯：排列、组合与剪枝', path: 'paradigm/backtracking' },
        { title: '贪心与分治', path: 'paradigm/greedy-divide' }
      ]},
      { title: '动态规划', children: [
        { title: '动态规划入门：状态、转移与空间优化', path: 'paradigm/dp-basics' },
        { title: '动态规划进阶：背包、区间与状态压缩', path: 'paradigm/dp-advanced' }
      ]}
    ]
  },
  {
    id: 'practice', title: '⑦ 工程与面试', desc: '缓存淘汰、跳表、海量数据处理，以及面试题型速查',
    children: [
      { title: '落地与复习', children: [
        { title: '缓存淘汰与跳表：LRU、LFU、SkipList', path: 'practice/cache-skiplist' },
        { title: '海量数据：位图、布隆过滤器与 TopK', path: 'practice/big-data' },
        { title: '面试高频题型与答题思路', path: 'practice/interview' }
      ]}
    ]
  }
];
