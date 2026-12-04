package tree;

import java.util.ArrayList;
import java.util.List;
import model.ElementoHotel;

public class TreeNode {
    private ElementoHotel data;
    private TreeNode parent;
    private List<TreeNode> children;

    public TreeNode(ElementoHotel data) {
        this.data = data;
        this.parent = null;
        this.children = new ArrayList<>();
    }

    public ElementoHotel getData() {
        return data;
    }

    public void setData(ElementoHotel data) {
        this.data = data;
    }

    public TreeNode getParent() {
        return parent;
    }

    public void setParent(TreeNode parent) {
        this.parent = parent;
    }

    public List<TreeNode> getChildren() {
        return children;
    }

    public void addChild(TreeNode child) {
        child.setParent(this);
        this.children.add(child);
    }
}
