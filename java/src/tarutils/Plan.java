package tarutils;

public class Plan {
	private String inputFileName;
	private String outputFileName;
	private long offset;
	private long size;
	
	public Plan(String inputFileName, String outputFileName,long offset, long size) {
		super();
		this.inputFileName = inputFileName;
		this.outputFileName = outputFileName;
		this.offset = offset;
		this.size = size;
	}
	
	public String getInputFileName() {
		return inputFileName;
	}
	
	public String getOutputFileName() {
		return outputFileName;
	}
	
	public long getOffset() {
		return offset;
	}
	
	public long getSize() {
		return size;
	}
	
}
