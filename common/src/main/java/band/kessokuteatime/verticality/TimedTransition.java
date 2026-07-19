package band.kessokuteatime.verticality;

final class TimedTransition {
	private final double durationSeconds;
	private double progress = 1.0;
	private boolean playing;

	TimedTransition(double durationSeconds) {
		this.durationSeconds = durationSeconds;
	}

	void play() {
		this.progress = 0.0;
		this.playing = true;
	}

	double advance(double elapsedSeconds) {
		if (!this.playing || elapsedSeconds <= 0.0) {
			return elapsedSeconds;
		}

		double remainingDuration = (1.0 - this.progress) * this.durationSeconds;
		double consumed = Math.min(elapsedSeconds, remainingDuration);
		this.progress = Math.min(1.0, this.progress + consumed / this.durationSeconds);
		this.playing = this.progress < 1.0;
		return elapsedSeconds - consumed;
	}

	double progress() {
		return this.progress;
	}

	boolean playing() {
		return this.playing;
	}
}
