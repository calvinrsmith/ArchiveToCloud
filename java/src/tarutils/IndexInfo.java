package tarutils;

public class IndexInfo {
	private long offset;
	private long size;
	
	public IndexInfo(long offset, long size) {
		this.offset = offset;
		this.size = size;
	}
	
	public long getOffset() {
		return offset;
	}
	
	public long getSize() {
		return size;
	}
	
}
