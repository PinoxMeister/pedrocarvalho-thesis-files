package pt.ulisboa.tecnico.surething.ledger;

public class MerkleTreeHead {
    private Long timestamp;
    private Long treeSize;
    private String merkleTreeRoot;

    public MerkleTreeHead(Long timestamp, Long treeSize, String merkleTreeRoot) {
        this.timestamp = timestamp;
        this.treeSize = treeSize;
        this.merkleTreeRoot = merkleTreeRoot;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public Long getTreeSize() {
        return treeSize;
    }

    public void setTreeSize(Long treeSize) {
        this.treeSize = treeSize;
    }

    public String getMerkleTreeRoot() {
        return merkleTreeRoot;
    }

    public void setMerkleTreeRoot(String merkleTreeRoot) {
        this.merkleTreeRoot = merkleTreeRoot;
    }

    @Override
    public String toString() {
        return "MerkleTreeHead{" +
                "timestamp=" + timestamp +
                ", treeSize=" + treeSize +
                ", merkleTreeRoot='" + merkleTreeRoot + '\'' +
                '}';
    }
}
