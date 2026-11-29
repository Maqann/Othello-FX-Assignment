package main;

import com.eudycontreras.othello.capsules.AgentMove;
import com.eudycontreras.othello.capsules.MoveWrapper;
import com.eudycontreras.othello.capsules.ObjectiveWrapper;
import com.eudycontreras.othello.controllers.AgentController;
import com.eudycontreras.othello.controllers.Agent;
import com.eudycontreras.othello.enumerations.PlayerTurn;
import com.eudycontreras.othello.models.GameBoardState;
import com.eudycontreras.othello.utilities.GameTreeUtility;

import java.util.List;

public class MinimaxAgent extends Agent{
	public MinimaxAgent() {
		this(PlayerTurn.PLAYER_ONE);
	}
	
	public MinimaxAgent(String name) {
		super(name, PlayerTurn.PLAYER_ONE);
	}
	
	public MinimaxAgent(PlayerTurn playerTurn) {
		super(playerTurn);
	}

	private static final int search_depth = 4;
	private static final int time_limit = 4500;
	private long startTime;

	@Override
	public AgentMove getMove(GameBoardState gameState) {
		startTime = System.currentTimeMillis();
		setSearchDepth(search_depth);

		List<ObjectiveWrapper> moves = AgentController.getAvailableMoves(gameState, playerTurn);

		if(moves.isEmpty()){
			return null;
		}

		PlayerTurn opponent = GameTreeUtility.getCounterPlayer(playerTurn);
		ObjectiveWrapper bestMove = moves.get(0);
		double bestValue = Double.NEGATIVE_INFINITY;
		double alpha = Double.NEGATIVE_INFINITY;
		double beta = Double.POSITIVE_INFINITY;

		nodesExamined++;

		for(ObjectiveWrapper move : moves){
			GameBoardState child = AgentController.getNewState(gameState, move);
			double value = alphaBeta(child, search_depth - 1, alpha, beta, opponent);

			if(value > bestValue){
				bestValue = value;
				bestMove = move;
			}
			alpha = Math.max(alpha, value);
		}
		return new MoveWrapper(bestMove);
	}

	private double alphaBeta(GameBoardState state, int depth, double alpha, double beta, PlayerTurn turn){
		nodesExamined++;

		PlayerTurn opponent = GameTreeUtility.getCounterPlayer(turn);
		List<ObjectiveWrapper> moves = AgentController.getAvailableMoves(state, turn);

		boolean endOfTime = System.currentTimeMillis() - startTime > time_limit;
		if(depth == 0 || moves.isEmpty() || endOfTime){
			return evaluate(state);
		}

		if(turn == playerTurn){
			double value = Double.NEGATIVE_INFINITY;
			for(ObjectiveWrapper move : moves){
				GameBoardState child = AgentController.getNewState(state, move);
				value = Math.max(value, alphaBeta(child, depth - 1, alpha, beta, opponent));
				if(value >= beta){
					prunedCounter++;
					break;
				}
				alpha = Math.max(alpha, value);
			}
			return value;
		} else {
			double value = Double.POSITIVE_INFINITY;
			for(ObjectiveWrapper move : moves){
				GameBoardState child = AgentController.getNewState(state, move);
				value = Math.min(value, alphaBeta(child, depth - 1, alpha, beta, opponent));
				if(value <= alpha){
					prunedCounter++;
					break;
				}
				beta = Math.min(beta, value);
			}
			return value;
		}
	}

	private double evaluate(GameBoardState state){
		//Type of heuristic evaluation can be chosen by passing HeuristicType.chooseTypeHere to getGameEvaluation
		return AgentController.getGameEvaluation(state, AgentController.HeuristicType.DIFFERENTIATION, playerTurn);
	}
}

