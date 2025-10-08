package pt.ulisboa.tecnico.surething.ledger;

import java.util.Arrays;

public class SignedTreeHead {
    private MerkleTreeHead MTH;
    private byte[] signature;

    public SignedTreeHead(MerkleTreeHead MTH, byte[] signature) {
        this.MTH = MTH;
        this.signature = signature;
    }

    public MerkleTreeHead getMTH() {
        return MTH;
    }

    public void setMTH(MerkleTreeHead MTH) {
        this.MTH = MTH;
    }

    public byte[] getSignature() {
        return signature;
    }

    public void setSignature(byte[] signature) {
        this.signature = signature;
    }

    @Override
    public String toString() {
        return "SignedTreeHead{" +
                "MTH=" + MTH +
                ", signature=" + Arrays.toString(signature) +
                '}';
    }
}
